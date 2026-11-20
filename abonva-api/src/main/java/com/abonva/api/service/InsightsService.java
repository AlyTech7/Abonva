package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.ChargeDtos.AnnualCompareItem;
import com.abonva.api.dto.ChargeDtos.InsightsResponse;
import com.abonva.api.dto.ChargeDtos.PriceHistoryResponse;
import com.abonva.api.dto.ChargeDtos.PricePoint;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InsightsService {

	private final SubscriptionRepository subscriptions;
	private final PriceHistoryRepository priceHistory;

	public InsightsService(SubscriptionRepository subscriptions, PriceHistoryRepository priceHistory) {
		this.subscriptions = subscriptions;
		this.priceHistory = priceHistory;
	}

	public PriceHistoryResponse priceHistory(Long userId, Long subscriptionId) {
		Subscription sub = subscriptions.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		List<PricePoint> points = priceHistory.findBySubscriptionIdOrderByRecordedAtAsc(subscriptionId).stream()
				.map(p -> new PricePoint(p.getRecordedAt(), p.getPrice()))
				.toList();
		return new PriceHistoryResponse(sub.getId(), sub.getName(), points);
	}

	public InsightsResponse insights(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal yearly = monthly.multiply(new BigDecimal("12")).setScale(2, RoundingMode.HALF_UP);

		List<AnnualCompareItem> opportunities = active.stream()
				.filter(s -> s.getBillingPeriod() == BillingPeriod.MONTHLY)
				.map(s -> {
					BigDecimal monthlyCost = s.getPrice().setScale(2, RoundingMode.HALF_UP);
					BigDecimal yearlyIfMonthly = monthlyCost.multiply(new BigDecimal("12")).setScale(2, RoundingMode.HALF_UP);
					// Estimación típica: plan anual ~ 2 meses gratis (10/12)
					BigDecimal yearlyPlan = monthlyCost.multiply(new BigDecimal("10")).setScale(2, RoundingMode.HALF_UP);
					BigDecimal saving = yearlyIfMonthly.subtract(yearlyPlan).setScale(2, RoundingMode.HALF_UP);
					return new AnnualCompareItem(
							s.getId(),
							s.getName(),
							monthlyCost,
							yearlyIfMonthly,
							yearlyPlan,
							saving,
							saving.compareTo(new BigDecimal("15")) >= 0);
				})
				.sorted(Comparator.comparing(AnnualCompareItem::potentialSaving).reversed())
				.limit(5)
				.toList();

		BigDecimal totalOpp = opportunities.stream()
				.filter(AnnualCompareItem::worthSwitching)
				.map(AnnualCompareItem::potentialSaving)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		String summary = totalOpp.compareTo(BigDecimal.ZERO) > 0
				? "Si pasas a plan anual en los candidatos destacados, podrías ahorrar ~"
						+ totalOpp + " EUR/año."
				: "No hay oportunidades claras de cambio a anual por ahora.";

		return new InsightsResponse(monthly, yearly, opportunities, summary);
	}
}
