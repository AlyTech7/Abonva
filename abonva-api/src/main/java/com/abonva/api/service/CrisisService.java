package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.CrisisPlan;
import com.abonva.api.dto.DashboardDtos.CrisisStep;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CrisisService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public CrisisService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public CrisisPlan buildPlan(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		BigDecimal current = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		BigDecimal budget = preferences.findByUserId(userId)
				.map(p -> p.getMonthlyBudget())
				.orElse(new BigDecimal("200.00"));

		BigDecimal overflow = current.subtract(budget).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

		List<Subscription> ranked = active.stream()
				.sorted(Comparator
						.comparingInt((Subscription s) -> painScore(s))
						.thenComparing((Subscription s) -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()),
								Comparator.reverseOrder()))
				.toList();

		List<CrisisStep> steps = new ArrayList<>();
		BigDecimal saved = BigDecimal.ZERO;
		BigDecimal target = overflow.compareTo(BigDecimal.ZERO) == 0
				? current.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP)
				: overflow;

		for (Subscription s : ranked) {
			if (saved.compareTo(target) >= 0) {
				break;
			}
			BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			steps.add(new CrisisStep(
					s.getId(),
					s.getName(),
					monthly,
					actionFor(s),
					why(s, monthly)));
			saved = saved.add(monthly);
		}

		BigDecimal after = current.subtract(saved).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
		boolean underBudget = after.compareTo(budget) <= 0;
		String summary = overflow.compareTo(BigDecimal.ZERO) > 0
				? "Modo crisis: te pasas " + overflow + " EUR. Con " + steps.size()
						+ " acciones bajas a " + after + " EUR/mes"
						+ (underBudget ? " (dentro de presupuesto)." : " (aún por encima; revisa más cortes).")
				: "No hay sobrecoste, pero el plan de choque libera " + saved
						+ " EUR/mes por si viene un mes tenso.";

		return new CrisisPlan(current, budget, overflow, after, saved.setScale(2, RoundingMode.HALF_UP), underBudget, summary, steps);
	}

	private int painScore(Subscription s) {
		String cat = s.getCategory() != null ? s.getCategory().getName() : "";
		if (s.getStatus() == SubscriptionStatus.TRIAL) {
			return 0;
		}
		if ("Streaming".equalsIgnoreCase(cat) || "Música".equalsIgnoreCase(cat)) {
			return 1;
		}
		if ("Productividad".equalsIgnoreCase(cat)) {
			return 2;
		}
		if ("Cloud".equalsIgnoreCase(cat) || "Salud".equalsIgnoreCase(cat)) {
			return 3;
		}
		return 2;
	}

	private String actionFor(Subscription s) {
		if (s.getStatus() == SubscriptionStatus.TRIAL) {
			return "CANCELAR_PRUEBA";
		}
		String cat = s.getCategory() != null ? s.getCategory().getName() : "";
		if ("Streaming".equalsIgnoreCase(cat) || "Música".equalsIgnoreCase(cat)) {
			return "PAUSAR";
		}
		if ("Productividad".equalsIgnoreCase(cat)) {
			return "BAJAR_PLAN";
		}
		return "REVISAR_CANCELAR";
	}

	private String why(Subscription s, BigDecimal monthly) {
		return switch (actionFor(s)) {
			case "CANCELAR_PRUEBA" -> "Prueba que convertirá a cobro (" + monthly + " EUR/mes).";
			case "PAUSAR" -> "Ocio sustituible: alto ahorro, bajo dolor.";
			case "BAJAR_PLAN" -> "Herramienta cara: busca plan anual o alternativa.";
			default -> "Impacto mensual " + monthly + " EUR: candidato a corte.";
		};
	}
}
