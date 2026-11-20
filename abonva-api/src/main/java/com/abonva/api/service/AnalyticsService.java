package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.CategoryShare;
import com.abonva.api.dto.DashboardDtos.CategoryShareResponse;
import com.abonva.api.dto.DashboardDtos.ReminderItem;
import com.abonva.api.dto.DashboardDtos.RemindersResponse;
import com.abonva.api.dto.DashboardDtos.RenewalPoint;
import com.abonva.api.dto.DashboardDtos.RenewalsResponse;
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
public class AnalyticsService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public AnalyticsService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public RenewalsResponse renewals(Long userId, int days) {
		int horizon = Math.max(7, Math.min(days, 90));
		LocalDate today = LocalDate.now();
		LocalDate end = today.plusDays(horizon);
		List<Subscription> active = active(userId);

		Map<LocalDate, BigDecimal> byDay = new LinkedHashMap<>();
		for (LocalDate d = today; !d.isAfter(end); d = d.plusDays(1)) {
			byDay.put(d, BigDecimal.ZERO);
		}
		for (Subscription s : active) {
			LocalDate next = s.getNextBillingDate();
			if (next == null) {
				continue;
			}
			while (!next.isAfter(end)) {
				if (!next.isBefore(today)) {
					byDay.merge(next, s.getPrice(), BigDecimal::add);
				}
				next = advance(next, s.getBillingPeriod());
				if (next.equals(s.getNextBillingDate())) {
					break;
				}
			}
		}

		List<RenewalPoint> points = new ArrayList<>();
		BigDecimal cumulative = BigDecimal.ZERO;
		int peakDay = 0;
		BigDecimal peakAmount = BigDecimal.ZERO;
		int i = 0;
		for (Map.Entry<LocalDate, BigDecimal> e : byDay.entrySet()) {
			BigDecimal dayTotal = e.getValue().setScale(2, RoundingMode.HALF_UP);
			cumulative = cumulative.add(dayTotal);
			points.add(new RenewalPoint(e.getKey(), dayTotal, cumulative.setScale(2, RoundingMode.HALF_UP)));
			if (dayTotal.compareTo(peakAmount) > 0) {
				peakAmount = dayTotal;
				peakDay = i;
			}
			i++;
		}

		String tip = peakAmount.compareTo(BigDecimal.ZERO) > 0
				? "Pico de salida: " + points.get(peakDay).date() + " (" + peakAmount + " EUR)."
				: "Sin renovaciones en el horizonte.";
		return new RenewalsResponse(horizon, cumulative.setScale(2, RoundingMode.HALF_UP), tip, points);
	}

	public CategoryShareResponse categoryShare(Long userId) {
		List<Subscription> active = active(userId);
		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		Map<String, CategoryAgg> map = new LinkedHashMap<>();
		for (Subscription s : active) {
			String name = s.getCategory() != null ? s.getCategory().getName() : "Sin categoría";
			String color = s.getCategory() != null ? s.getCategory().getColor() : "#8B9BB0";
			BigDecimal m = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			map.compute(name, (k, agg) -> {
				if (agg == null) {
					return new CategoryAgg(color, m, 1);
				}
				agg.amount = agg.amount.add(m);
				agg.count++;
				return agg;
			});
		}

		List<CategoryShare> shares = map.entrySet().stream()
				.sorted((a, b) -> b.getValue().amount.compareTo(a.getValue().amount))
				.map(e -> {
					int pct = monthly.compareTo(BigDecimal.ZERO) == 0
							? 0
							: e.getValue()
									.amount
									.multiply(new BigDecimal("100"))
									.divide(monthly, 0, RoundingMode.HALF_UP)
									.intValue();
					return new CategoryShare(
							e.getKey(),
							e.getValue().color,
							e.getValue().amount.setScale(2, RoundingMode.HALF_UP),
							pct,
							e.getValue().count);
				})
				.toList();

		return new CategoryShareResponse(monthly, shares);
	}

	public RemindersResponse reminders(Long userId) {
		List<Subscription> active = active(userId);
		BigDecimal budget = preferences.findByUserId(userId)
				.map(p -> p.getMonthlyBudget())
				.orElse(new BigDecimal("200.00"));
		LocalDate today = LocalDate.now();
		List<ReminderItem> items = new ArrayList<>();

		for (Subscription s : active) {
			long days = ChronoUnit.DAYS.between(today, s.getNextBillingDate());
			if (s.getStatus() == SubscriptionStatus.TRIAL && days <= 7) {
				items.add(new ReminderItem(
						"TRIAL",
						"HIGH",
						s.getId(),
						s.getName(),
						"La prueba termina en " + Math.max(days, 0) + "d. Decide antes del cobro.",
						s.getNextBillingDate()));
			}
			if (s.getBillingPeriod() == BillingPeriod.YEARLY && days <= 21) {
				items.add(new ReminderItem(
						"YEARLY",
						"MEDIUM",
						s.getId(),
						s.getName(),
						"Renovación anual en " + Math.max(days, 0) + "d (" + s.getPrice() + " EUR).",
						s.getNextBillingDate()));
			}
			BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			if (budget.compareTo(BigDecimal.ZERO) > 0
					&& monthly.multiply(new BigDecimal("100")).divide(budget, 0, RoundingMode.HALF_UP).intValue() >= 20) {
				items.add(new ReminderItem(
						"HEAVY",
						"MEDIUM",
						s.getId(),
						s.getName(),
						"Pesa ≥20% del presupuesto (" + monthly + " EUR/mes).",
						s.getNextBillingDate()));
			}
			if (days <= 1) {
				items.add(new ReminderItem(
						"IMMINENT",
						"CRITICAL",
						s.getId(),
						s.getName(),
						days <= 0 ? "Cobro hoy." : "Cobro mañana.",
						s.getNextBillingDate()));
			}
		}

		items.sort(Comparator
				.comparing((ReminderItem r) -> severityRank(r.severity()))
				.thenComparing(ReminderItem::date));

		String summary = items.isEmpty()
				? "Sin recordatorios urgentes."
				: items.size() + " recordatorios activos (prioriza CRITICAL/HIGH).";
		return new RemindersResponse(summary, items);
	}

	private List<Subscription> active(Long userId) {
		return subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
	}

	private static LocalDate advance(LocalDate from, BillingPeriod period) {
		return switch (period) {
			case WEEKLY -> from.plusWeeks(1);
			case MONTHLY -> from.plusMonths(1);
			case QUARTERLY -> from.plusMonths(3);
			case YEARLY -> from.plusYears(1);
			case CUSTOM -> from.plusMonths(1);
		};
	}

	private static int severityRank(String severity) {
		return switch (severity) {
			case "CRITICAL" -> 0;
			case "HIGH" -> 1;
			case "MEDIUM" -> 2;
			default -> 3;
		};
	}

	private static final class CategoryAgg {
		final String color;
		BigDecimal amount;
		int count;

		CategoryAgg(String color, BigDecimal amount, int count) {
			this.color = color;
			this.amount = amount;
			this.count = count;
		}
	}
}
