package com.abonva.api.service;

import com.abonva.api.domain.PriceHistory;
import com.abonva.api.domain.Subscription;
import com.abonva.api.dto.ChargeDtos.PriceRiseItem;
import com.abonva.api.dto.ChargeDtos.PriceRisesResponse;
import com.abonva.api.dto.DashboardDtos.AnomalyItem;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PriceAlertService {

	private final SubscriptionRepository subscriptions;
	private final PriceHistoryRepository priceHistory;

	public PriceAlertService(SubscriptionRepository subscriptions, PriceHistoryRepository priceHistory) {
		this.subscriptions = subscriptions;
		this.priceHistory = priceHistory;
	}

	public PriceRisesResponse detectRises(Long userId) {
		List<PriceRiseItem> rises = new ArrayList<>();
		for (Subscription sub : subscriptions.findByUserIdOrderByNextBillingDateAsc(userId)) {
			List<PriceHistory> history = priceHistory.findBySubscriptionIdOrderByRecordedAtAsc(sub.getId());
			if (history.size() < 2) {
				continue;
			}
			PriceHistory previous = history.get(history.size() - 2);
			PriceHistory current = history.get(history.size() - 1);
			if (current.getPrice().compareTo(previous.getPrice()) <= 0) {
				continue;
			}
			BigDecimal increase = current.getPrice().subtract(previous.getPrice()).setScale(2, RoundingMode.HALF_UP);
			BigDecimal percent = previous.getPrice().compareTo(BigDecimal.ZERO) == 0
					? BigDecimal.ZERO
					: increase.multiply(new BigDecimal("100"))
							.divide(previous.getPrice(), 1, RoundingMode.HALF_UP);
			rises.add(new PriceRiseItem(
					sub.getId(),
					sub.getName(),
					previous.getPrice(),
					current.getPrice(),
					increase,
					percent,
					current.getRecordedAt()));
		}
		rises.sort(Comparator.comparing(PriceRiseItem::increase).reversed());
		String summary = rises.isEmpty()
				? "Ninguna subida de precio detectada en tu historial."
				: rises.size() + " subida(s) detectada(s). La mayor: "
						+ rises.getFirst().name() + " (+" + rises.getFirst().increase() + " €).";
		return new PriceRisesResponse(rises, summary);
	}

	public List<AnomalyItem> asAnomalies(Long userId) {
		return detectRises(userId).rises().stream()
				.map(r -> new AnomalyItem(
						"PRICE_RISE",
						r.increasePercent().compareTo(new BigDecimal("10")) >= 0 ? "HIGH" : "MEDIUM",
						r.subscriptionId(),
						r.name(),
						"Subió de " + r.previousPrice() + " € a " + r.currentPrice()
								+ " € (+" + r.increase() + " €, " + r.increasePercent() + "%)."))
				.toList();
	}
}
