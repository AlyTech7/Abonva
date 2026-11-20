package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.CalendarDay;
import com.abonva.api.dto.DashboardDtos.CalendarEvent;
import com.abonva.api.dto.DashboardDtos.CalendarResponse;
import com.abonva.api.dto.DashboardDtos.HealthFactor;
import com.abonva.api.dto.DashboardDtos.HealthBreakdown;
import com.abonva.api.dto.DashboardDtos.UpcomingCharge;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CalendarService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public CalendarService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public CalendarResponse month(Long userId, Integer year, Integer month) {
		YearMonth ym = (year == null || month == null) ? YearMonth.now() : YearMonth.of(year, month);
		LocalDate start = ym.atDay(1);
		LocalDate end = ym.atEndOfMonth();

		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		List<CalendarDay> days = new ArrayList<>();
		for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
			LocalDate day = d;
			List<CalendarEvent> events = active.stream()
					.filter(s -> s.getNextBillingDate().equals(day))
					.map(s -> new CalendarEvent(
							s.getId(),
							s.getName(),
							s.getPrice(),
							s.getCategory() != null ? s.getCategory().getColor() : "#8B9BB0"))
					.toList();
			if (!events.isEmpty()) {
				BigDecimal total = events.stream().map(CalendarEvent::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
				days.add(new CalendarDay(day, total, events));
			}
		}
		return new CalendarResponse(ym.toString(), days);
	}

	public HealthBreakdown healthBreakdown(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal budget = preferences.findByUserId(userId)
				.map(p -> p.getMonthlyBudget())
				.orElse(new BigDecimal("200.00"));
		int usage = budget.compareTo(BigDecimal.ZERO) <= 0
				? 0
				: monthly.multiply(new BigDecimal("100")).divide(budget, 0, RoundingMode.HALF_UP).intValue();

		List<UpcomingCharge> upcoming = active.stream()
				.sorted(Comparator.comparing(Subscription::getNextBillingDate))
				.map(s -> new UpcomingCharge(
						s.getId(),
						s.getName(),
						s.getPrice(),
						s.getNextBillingDate(),
						s.getCategory() != null ? s.getCategory().getName() : "N/A",
						(int) ChronoUnit.DAYS.between(LocalDate.now(), s.getNextBillingDate())))
				.toList();

		List<HealthFactor> factors = new ArrayList<>();
		int score = 100;
		int budgetHit = usage > 100 ? 35 : usage > 80 ? 20 : usage > 60 ? 8 : 0;
		score -= budgetHit;
		factors.add(new HealthFactor(
				"Presupuesto",
				-budgetHit,
				usage + "% del tope (" + monthly + " / " + budget + " EUR)"));

		int countHit = active.size() > 12 ? 15 : active.size() > 8 ? 8 : 0;
		score -= countHit;
		factors.add(new HealthFactor(
				"Cantidad",
				-countHit,
				active.size() + " suscripciones activas/prueba"));

		long soon = upcoming.stream().filter(u -> u.daysUntil() <= 2).count();
		int soonHit = (int) soon * 3;
		score -= soonHit;
		factors.add(new HealthFactor(
				"Proximidad de cobros",
				-soonHit,
				soon + " cobros en <= 2 dias"));

		score = Math.max(12, Math.min(100, score));
		String tip = score >= 80
				? "Salud alta: mantén revisión mensual."
				: score >= 60
						? "Revisa streaming y pruebas antes de renovar."
						: "Activa modo crisis: estás fuera de control de presupuesto o saturado.";
		return new HealthBreakdown(score, factors, tip);
	}
}
