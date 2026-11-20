package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.SimulationResponse;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SimulationService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public SimulationService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public SimulationResponse simulateCancel(Long userId, List<Long> subscriptionIds) {
		if (subscriptionIds == null || subscriptionIds.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica al menos una suscripción");
		}
		Set<Long> ids = new HashSet<>(subscriptionIds);
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		BigDecimal current = BigDecimal.ZERO;
		BigDecimal after = BigDecimal.ZERO;
		BigDecimal saved = BigDecimal.ZERO;
		List<String> cancelled = new java.util.ArrayList<>();

		for (Subscription s : active) {
			BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			current = current.add(monthly);
			if (ids.contains(s.getId())) {
				saved = saved.add(monthly);
				cancelled.add(s.getName());
			} else {
				after = after.add(monthly);
			}
		}

		current = current.setScale(2, RoundingMode.HALF_UP);
		after = after.setScale(2, RoundingMode.HALF_UP);
		saved = saved.setScale(2, RoundingMode.HALF_UP);
		BigDecimal yearly = saved.multiply(new BigDecimal("12")).setScale(2, RoundingMode.HALF_UP);

		BigDecimal budget = preferences.findByUserId(userId)
				.map(p -> p.getMonthlyBudget())
				.orElse(new BigDecimal("200.00"));
		int usageAfter = budget.compareTo(BigDecimal.ZERO) <= 0
				? 0
				: after.multiply(new BigDecimal("100")).divide(budget, 0, RoundingMode.HALF_UP).intValue();

		String narrative = cancelled.isEmpty()
				? "No se encontraron suscripciones a cancelar."
				: "Si cancelas " + String.join(", ", cancelled) + " ahorras " + saved
						+ " EUR/mes (" + yearly + " EUR/año). Tu nuevo gasto sería " + after + " EUR/mes.";

		return new SimulationResponse(current, after, saved, yearly, usageAfter, cancelled, narrative);
	}
}
