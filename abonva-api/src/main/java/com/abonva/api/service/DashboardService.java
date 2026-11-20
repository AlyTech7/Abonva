package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserPreferences;
import com.abonva.api.dto.DashboardDtos.CategorySpend;
import com.abonva.api.dto.DashboardDtos.DashboardResponse;
import com.abonva.api.dto.DashboardDtos.ForecastPoint;
import com.abonva.api.dto.DashboardDtos.UpcomingCharge;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public DashboardService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public DashboardResponse dashboard(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal yearly = monthly.multiply(new BigDecimal("12")).setScale(2, RoundingMode.HALF_UP);

		UserPreferences prefs = preferences.findByUserId(userId).orElseGet(() -> {
			UserPreferences fallback = new UserPreferences();
			fallback.setMonthlyBudget(new BigDecimal("200.00"));
			return fallback;
		});

		int usage = prefs.getMonthlyBudget().compareTo(BigDecimal.ZERO) <= 0
				? 0
				: monthly.multiply(new BigDecimal("100"))
						.divide(prefs.getMonthlyBudget(), 0, RoundingMode.HALF_UP)
						.intValue();

		List<UpcomingCharge> upcoming = active.stream()
				.sorted(Comparator.comparing(Subscription::getNextBillingDate))
				.limit(8)
				.map(s -> {
					long days = ChronoUnit.DAYS.between(LocalDate.now(), s.getNextBillingDate());
					return new UpcomingCharge(
							s.getId(),
							s.getName(),
							s.getPrice(),
							s.getNextBillingDate(),
							s.getCategory() != null ? s.getCategory().getName() : "Sin categoría",
							(int) days);
				})
				.toList();

		Map<String, CategorySpend> byCat = new LinkedHashMap<>();
		for (Subscription s : active) {
			String name = s.getCategory() != null ? s.getCategory().getName() : "Sin categoría";
			String color = s.getCategory() != null ? s.getCategory().getColor() : "#8B9BB0";
			BigDecimal amount = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			byCat.merge(name, new CategorySpend(name, color, amount), (a, b) ->
					new CategorySpend(a.category(), a.color(), a.amount().add(b.amount())));
		}

		List<ForecastPoint> forecast = List.of(
				new ForecastPoint("30d", monthly),
				new ForecastPoint("90d", monthly.multiply(new BigDecimal("3")).setScale(2, RoundingMode.HALF_UP)),
				new ForecastPoint("365d", yearly));

		int health = computeHealth(usage, active.size(), upcoming);
		return new DashboardResponse(
				monthly,
				yearly,
				prefs.getMonthlyBudget(),
				Math.min(usage, 999),
				health,
				upcoming,
				new ArrayList<>(byCat.values()),
				forecast);
	}

	private int computeHealth(int usage, int count, List<UpcomingCharge> upcoming) {
		int score = 100;
		if (usage > 100) {
			score -= 35;
		} else if (usage > 80) {
			score -= 20;
		} else if (usage > 60) {
			score -= 8;
		}
		if (count > 12) {
			score -= 15;
		} else if (count > 8) {
			score -= 8;
		}
		long soon = upcoming.stream().filter(u -> u.daysUntil() <= 2).count();
		score -= (int) soon * 3;
		return Math.max(12, Math.min(100, score));
	}
}
