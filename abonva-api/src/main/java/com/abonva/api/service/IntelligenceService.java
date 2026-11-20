package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserPreferences;
import com.abonva.api.dto.DashboardDtos.DigestHighlight;
import com.abonva.api.dto.DashboardDtos.DigestResponse;
import com.abonva.api.dto.DashboardDtos.SavingsGoalResponse;
import com.abonva.api.dto.DashboardDtos.WatchlistItem;
import com.abonva.api.dto.DashboardDtos.WatchlistResponse;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class IntelligenceService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;
	private final AnomalyService anomalyService;
	private final AnalyticsService analyticsService;

	public IntelligenceService(
			SubscriptionRepository subscriptions,
			UserPreferencesRepository preferences,
			AnomalyService anomalyService,
			AnalyticsService analyticsService) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
		this.anomalyService = anomalyService;
		this.analyticsService = analyticsService;
	}

	public DigestResponse digest(Long userId) {
		List<Subscription> active = active(userId);
		UserPreferences prefs = prefs(userId);
		BigDecimal monthly = sumMonthly(active);
		BigDecimal budget = prefs.getMonthlyBudget();
		int usage = budget.compareTo(BigDecimal.ZERO) <= 0
				? 0
				: monthly.multiply(new BigDecimal("100")).divide(budget, 0, RoundingMode.HALF_UP).intValue();

		LocalDate today = LocalDate.now();
		long due7 = active.stream()
				.filter(s -> {
					long d = ChronoUnit.DAYS.between(today, s.getNextBillingDate());
					return d >= 0 && d <= 7;
				})
				.count();
		long trials = active.stream().filter(s -> s.getStatus() == SubscriptionStatus.TRIAL).count();
		int anomalies = anomalyService.detect(userId).size();
		BigDecimal outflow30 = analyticsService.renewals(userId, 30).totalOutflow();

		List<DigestHighlight> highlights = new ArrayList<>();
		highlights.add(new DigestHighlight(
				"PRESUPUESTO",
				usage > 100 ? "CRITICAL" : usage > 80 ? "WARN" : "OK",
				"Uso del tope: " + usage + "% (" + monthly + " / " + budget + " EUR)."));
		highlights.add(new DigestHighlight(
				"COBROS",
				due7 > 3 ? "WARN" : "OK",
				due7 + " cobros en los próximos 7 días."));
		highlights.add(new DigestHighlight(
				"PRUEBAS",
				trials > 0 ? "WARN" : "OK",
				trials + " suscripciones en trial."));
		highlights.add(new DigestHighlight(
				"ANOMALÍAS",
				anomalies > 0 ? "WARN" : "OK",
				anomalies + " señales abiertas en el radar."));
		highlights.add(new DigestHighlight(
				"OUTFLOW",
				"INFO",
				"Salida acumulada a 30d: " + outflow30 + " EUR."));

		String headline = usage > 100
				? "Semana tensa: estás por encima del presupuesto."
				: due7 >= 4
						? "Semana de cobros densos: revisa el calendario."
						: "Semana estable: mantén el ritmo de revisión.";

		String action = usage > 100
				? "Abre el modo crisis y ejecuta 1-2 pausas de ocio."
				: trials > 0
						? "Cierra o confirma las pruebas antes del cobro."
						: "Fija un candidato de la watchlist y simula el corte.";

		return new DigestResponse(
				headline,
				action,
				monthly,
				budget,
				usage,
				(int) due7,
				(int) trials,
				anomalies,
				outflow30,
				highlights);
	}

	public WatchlistResponse watchlist(Long userId) {
		List<Subscription> active = active(userId);
		List<WatchlistItem> items = active.stream()
				.map(s -> {
					BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
					int cancelScore = cancelScore(s, monthly);
					return new WatchlistItem(
							s.getId(),
							s.getName(),
							s.getCategory() != null ? s.getCategory().getName() : "N/A",
							monthly,
							cancelScore,
							recommendation(s, cancelScore),
							reason(s, monthly, cancelScore));
				})
				.sorted(Comparator.comparingInt(WatchlistItem::cancelScore).reversed())
				.limit(8)
				.toList();

		BigDecimal potential = items.stream()
				.filter(i -> i.cancelScore() >= 55)
				.map(WatchlistItem::monthly)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		String summary = items.isEmpty()
				? "Sin candidatos."
				: "Top " + items.size() + " candidatos · potencial ≥55: " + potential + " EUR/mes.";
		return new WatchlistResponse(summary, potential, items);
	}

	public SavingsGoalResponse savingsGoal(Long userId) {
		List<Subscription> active = active(userId);
		UserPreferences prefs = prefs(userId);
		BigDecimal monthly = sumMonthly(active);
		BigDecimal budget = prefs.getMonthlyBudget();
		BigDecimal goal = prefs.getSavingsGoal() != null ? prefs.getSavingsGoal() : new BigDecimal("40.00");
		BigDecimal headroom = budget.subtract(monthly).setScale(2, RoundingMode.HALF_UP);
		BigDecimal progress = headroom.max(BigDecimal.ZERO);
		int percent = goal.compareTo(BigDecimal.ZERO) <= 0
				? 100
				: progress.multiply(new BigDecimal("100")).divide(goal, 0, RoundingMode.HALF_UP).intValue();
		percent = Math.min(100, Math.max(0, percent));
		boolean onTrack = headroom.compareTo(goal) >= 0;
		String tip = onTrack
				? "Meta cubierta: te sobran " + headroom + " EUR bajo el tope."
				: "Te faltan " + goal.subtract(progress).max(BigDecimal.ZERO) + " EUR/mes: corta un candidato de watchlist.";
		return new SavingsGoalResponse(goal, progress, percent, headroom, onTrack, tip);
	}

	private List<Subscription> active(Long userId) {
		return subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
	}

	private UserPreferences prefs(Long userId) {
		return preferences.findByUserId(userId).orElseGet(() -> {
			UserPreferences p = new UserPreferences();
			p.setMonthlyBudget(new BigDecimal("200.00"));
			p.setSavingsGoal(new BigDecimal("40.00"));
			return p;
		});
	}

	private static BigDecimal sumMonthly(List<Subscription> active) {
		return active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
	}

	private static int cancelScore(Subscription s, BigDecimal monthly) {
		int score = 30;
		String cat = s.getCategory() != null ? s.getCategory().getName() : "";
		if (s.getStatus() == SubscriptionStatus.TRIAL) {
			score += 35;
		}
		if ("Streaming".equalsIgnoreCase(cat) || "Música".equalsIgnoreCase(cat)) {
			score += 20;
		}
		if ("Productividad".equalsIgnoreCase(cat)) {
			score += 8;
		}
		if (monthly.compareTo(new BigDecimal("15")) >= 0) {
			score += 15;
		}
		if (monthly.compareTo(new BigDecimal("30")) >= 0) {
			score += 10;
		}
		if (s.isPinned()) {
			score -= 25;
		}
		return Math.max(0, Math.min(100, score));
	}

	private static String recommendation(Subscription s, int score) {
		if (s.getStatus() == SubscriptionStatus.TRIAL) {
			return "CANCELAR_PRUEBA";
		}
		if (score >= 70) {
			return "CANCELAR";
		}
		if (score >= 55) {
			return "PAUSAR";
		}
		return "VIGILAR";
	}

	private static String reason(Subscription s, BigDecimal monthly, int score) {
		return "Score " + score + " · " + monthly + " EUR/mes · "
				+ (s.getStatus() == SubscriptionStatus.TRIAL ? "trial" : "activo")
				+ (s.isPinned() ? " · fijada" : "");
	}
}
