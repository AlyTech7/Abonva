package com.valo.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ChargeDtos {
	private ChargeDtos() {}

	public record ChargeResponse(
			Long id,
			Long subscriptionId,
			String subscriptionName,
			LocalDate chargeDate,
			BigDecimal amount,
			String status) {}

	public record PricePoint(Instant recordedAt, BigDecimal price) {}

	public record PriceHistoryResponse(Long subscriptionId, String name, List<PricePoint> points) {}

	public record AnnualCompareItem(
			Long subscriptionId,
			String name,
			BigDecimal monthlyCost,
			BigDecimal yearlyIfMonthly,
			BigDecimal yearlyPlanEstimate,
			BigDecimal potentialSaving,
			boolean worthSwitching) {}

	public record InsightsResponse(
			BigDecimal monthlySpend,
			BigDecimal yearlySpend,
			List<AnnualCompareItem> annualOpportunities,
			String summary) {}
}
