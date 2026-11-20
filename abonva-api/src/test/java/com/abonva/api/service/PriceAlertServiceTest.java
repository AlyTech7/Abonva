package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.abonva.api.domain.PriceHistory;
import com.abonva.api.domain.Subscription;
import com.abonva.api.dto.ChargeDtos.PriceRisesResponse;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceAlertServiceTest {

	@Mock SubscriptionRepository subscriptions;
	@Mock PriceHistoryRepository priceHistory;
	@InjectMocks PriceAlertService service;

	@Test
	void detectsRiseBetweenLastTwoPoints() {
		Subscription sub = new Subscription();
		sub.setId(7L);
		sub.setName("Netflix");
		when(subscriptions.findByUserIdOrderByNextBillingDateAsc(1L)).thenReturn(List.of(sub));

		PriceHistory older = new PriceHistory();
		older.setPrice(new BigDecimal("10.00"));
		older.setRecordedAt(Instant.parse("2026-01-01T00:00:00Z"));
		PriceHistory newer = new PriceHistory();
		newer.setPrice(new BigDecimal("13.00"));
		newer.setRecordedAt(Instant.parse("2026-06-01T00:00:00Z"));
		when(priceHistory.findBySubscriptionIdOrderByRecordedAtAsc(7L)).thenReturn(List.of(older, newer));

		PriceRisesResponse res = service.detectRises(1L);
		assertEquals(1, res.rises().size());
		assertEquals(new BigDecimal("3.00"), res.rises().getFirst().increase());
		assertTrue(res.summary().contains("Netflix"));
	}
}
