package com.abonva.api.dto;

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

	public record PriceRiseItem(
			Long subscriptionId,
			String name,
			BigDecimal previousPrice,
			BigDecimal currentPrice,
			BigDecimal increase,
			BigDecimal increasePercent,
			Instant detectedAt) {}

	public record PriceRisesResponse(List<PriceRiseItem> rises, String summary) {}

	public record CancelGuide(
			String service,
			String cancelUrl,
			List<String> steps,
			String letterTemplate) {}

	public record WrappedResponse(
			int year,
			BigDecimal totalSpent,
			int subscriptionCount,
			String topCategory,
			BigDecimal topCategorySpend,
			String mostExpensive,
			BigDecimal mostExpensiveMonthly,
			String shareText) {}
}
