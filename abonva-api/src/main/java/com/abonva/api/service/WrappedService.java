package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.ChargeDtos.WrappedResponse;
import com.abonva.api.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WrappedService {

	private final SubscriptionRepository subscriptions;

	public WrappedService(SubscriptionRepository subscriptions) {
		this.subscriptions = subscriptions;
	}

	public WrappedResponse wrapped(Long userId, Integer yearOpt) {
		int year = yearOpt != null ? yearOpt : Year.now().getValue();
		List<Subscription> all = subscriptions.findByUserIdOrderByNextBillingDateAsc(userId);
		List<Subscription> billable = all.stream()
				.filter(s -> s.getStatus() != SubscriptionStatus.CANCELLED)
				.toList();

		BigDecimal monthly = billable.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		// Estimación anual proyectada (no ledger histórico completo)
		BigDecimal totalSpent = monthly.multiply(new BigDecimal("12")).setScale(2, RoundingMode.HALF_UP);

		Map<String, BigDecimal> byCat = new LinkedHashMap<>();
		for (Subscription s : billable) {
			String cat = s.getCategory() != null ? s.getCategory().getName() : "Otros";
			byCat.merge(cat, MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()), BigDecimal::add);
		}
		String topCategory = byCat.entrySet().stream()
				.max(Map.Entry.comparingByValue())
				.map(Map.Entry::getKey)
				.orElse("—");
		BigDecimal topSpend = byCat.getOrDefault(topCategory, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

		Subscription most = billable.stream()
				.max(Comparator.comparing(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod())))
				.orElse(null);
		String mostName = most != null ? most.getName() : "—";
		BigDecimal mostMonthly = most != null
				? MoneyMath.toMonthly(most.getPrice(), most.getBillingPeriod()).setScale(2, RoundingMode.HALF_UP)
				: BigDecimal.ZERO;

		String share = "Mi Abonva Wrapped " + year + ": " + totalSpent + " € en suscripciones ("
				+ billable.size() + " servicios). Top: " + topCategory + ". #AbonvaWrapped";

		return new WrappedResponse(
				year,
				totalSpent,
				billable.size(),
				topCategory,
				topSpend,
				mostName,
				mostMonthly,
				share);
	}
}
