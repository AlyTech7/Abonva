package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.AnomalyItem;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AnomalyService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;
	private final PriceAlertService priceAlerts;

	public AnomalyService(
			SubscriptionRepository subscriptions,
			UserPreferencesRepository preferences,
			PriceAlertService priceAlerts) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
		this.priceAlerts = priceAlerts;
	}

	public List<AnomalyItem> detect(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId,
				List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
		List<AnomalyItem> items = new ArrayList<>(priceAlerts.asAnomalies(userId));

		Map<String, Integer> nameCount = new HashMap<>();
		for (Subscription s : active) {
			String key = normalize(s.getName());
			nameCount.merge(key, 1, Integer::sum);
		}
		for (Subscription s : active) {
			if (nameCount.getOrDefault(normalize(s.getName()), 0) > 1) {
				items.add(new AnomalyItem(
						"DUPLICATE",
						"HIGH",
						s.getId(),
						s.getName(),
						"Posible duplicado: hay más de una suscripción con el mismo nombre."));
			}
		}

		Map<String, Long> streamingLike = new HashMap<>();
		for (Subscription s : active) {
			String cat = s.getCategory() != null ? s.getCategory().getName() : "";
			if ("Streaming".equalsIgnoreCase(cat) || "Música".equalsIgnoreCase(cat)) {
				streamingLike.merge(cat.toLowerCase(Locale.ROOT), 1L, Long::sum);
			}
		}
		streamingLike.forEach((cat, count) -> {
			if (count >= 3) {
				items.add(new AnomalyItem(
						"OVERLAP",
						"MEDIUM",
						null,
						cat,
						"Solape en " + cat + ": " + count + " servicios. Revisar si el catálogo se repite."));
			}
		});

		for (Subscription s : active) {
			if (s.getStatus() == SubscriptionStatus.TRIAL) {
				items.add(new AnomalyItem(
						"TRIAL_RISK",
						"HIGH",
						s.getId(),
						s.getName(),
						"Prueba activa: se convertirá en cobro el " + s.getNextBillingDate() + "."));
			}
		}

		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		preferences.findByUserId(userId).ifPresent(prefs -> {
			if (prefs.getMonthlyBudget().compareTo(BigDecimal.ZERO) > 0
					&& monthly.compareTo(prefs.getMonthlyBudget()) > 0) {
				BigDecimal over = monthly.subtract(prefs.getMonthlyBudget()).setScale(2, RoundingMode.HALF_UP);
				items.add(new AnomalyItem(
						"BUDGET_OVER",
						"HIGH",
						null,
						"Presupuesto",
						"Te pasas " + over + " EUR del presupuesto mensual."));
			}
		});

		for (Subscription s : active) {
			BigDecimal monthlyPrice = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			if (monthlyPrice.compareTo(new BigDecimal("40")) >= 0) {
				items.add(new AnomalyItem(
						"HIGH_COST",
						"MEDIUM",
						s.getId(),
						s.getName(),
						"Coste elevado (" + monthlyPrice + " EUR/mes). Candidato a simulación de corte."));
			}
		}

		return items.stream().distinct().limit(12).toList();
	}

	private String normalize(String name) {
		return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
	}
}
