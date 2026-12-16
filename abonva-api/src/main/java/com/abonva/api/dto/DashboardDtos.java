package com.abonva.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class DashboardDtos {
	private DashboardDtos() {}

	public record DashboardResponse(
			BigDecimal monthlySpend,
			BigDecimal yearlySpend,
			BigDecimal monthlyBudget,
			int budgetUsagePercent,
			int healthScore,
			List<UpcomingCharge> upcoming,
			List<CategorySpend> byCategory,
			List<ForecastPoint> forecast) {}

	public record UpcomingCharge(
			Long subscriptionId,
			String name,
			BigDecimal price,
			LocalDate date,
			String categoryName,
			int daysUntil) {}

	public record CategorySpend(String category, String color, BigDecimal amount) {}

	public record ForecastPoint(String label, BigDecimal amount) {}

	public record CutRecommendation(
			Long subscriptionId,
			String name,
			BigDecimal monthlySaving,
			String reason,
			int priority) {}

	/** engine: local | gemini | hybrid (cortes locales + resumen Gemini) */
	public record AiRecommendResponse(
			List<CutRecommendation> cuts, String summary, BigDecimal potentialMonthlySaving, String engine) {}

	public record AiChatRequest(@NotBlank String message) {}

	public record AiChatResponse(String reply, String engine) {}

	public record AnomalyItem(
			String type,
			String severity,
			Long subscriptionId,
			String label,
			String message) {}

	public record SimulationRequest(java.util.List<Long> subscriptionIds) {}

	public record SimulationResponse(
			BigDecimal currentMonthly,
			BigDecimal afterMonthly,
			BigDecimal monthlySaving,
			BigDecimal yearlySaving,
			int budgetUsageAfterPercent,
			java.util.List<String> cancelledNames,
			String narrative) {}

	public record InvoiceParseRequest(@NotBlank String text) {}

	public record ParsedInvoice(
			String name,
			BigDecimal price,
			String billingPeriod,
			java.time.LocalDate nextBillingDate,
			String categoryHint,
			double confidence) {}

	public record AlertItem(
			Long subscriptionId,
			String name,
			LocalDate date,
			int daysUntil,
			String severity,
			String message) {}

	public record CrisisStep(
			Long subscriptionId,
			String name,
			BigDecimal monthlySaving,
			String action,
			String reason) {}

	public record CrisisPlan(
			BigDecimal currentMonthly,
			BigDecimal budget,
			BigDecimal overflow,
			BigDecimal afterMonthly,
			BigDecimal totalSaving,
			boolean underBudget,
			String summary,
			List<CrisisStep> steps) {}

	public record CalendarEvent(Long subscriptionId, String name, BigDecimal amount, String color) {}

	public record CalendarDay(LocalDate date, BigDecimal total, List<CalendarEvent> events) {}

	public record CalendarResponse(String month, List<CalendarDay> days) {}

	public record HealthFactor(String label, int impact, String detail) {}

	public record HealthBreakdown(int score, List<HealthFactor> factors, String tip) {}

	public record RenewalPoint(LocalDate date, BigDecimal dayTotal, BigDecimal cumulative) {}

	public record RenewalsResponse(int horizonDays, BigDecimal totalOutflow, String tip, List<RenewalPoint> points) {}

	public record CategoryShare(String category, String color, BigDecimal amount, int percent, int count) {}

	public record CategoryShareResponse(BigDecimal monthlyTotal, List<CategoryShare> categories) {}

	public record ReminderItem(
			String type, String severity, Long subscriptionId, String name, String message, LocalDate date) {}

	public record RemindersResponse(String summary, List<ReminderItem> items) {}

	public record DigestHighlight(String label, String tone, String detail) {}

	public record DigestResponse(
			String headline,
			String action,
			BigDecimal monthlySpend,
			BigDecimal budget,
			int budgetUsagePercent,
			int chargesNext7Days,
			int trials,
			int anomalies,
			BigDecimal outflow30,
			List<DigestHighlight> highlights) {}

	public record WatchlistItem(
			Long subscriptionId,
			String name,
			String category,
			BigDecimal monthly,
			int cancelScore,
			String recommendation,
			String reason) {}

	public record WatchlistResponse(String summary, BigDecimal potentialMonthlySaving, List<WatchlistItem> items) {}

	public record SavingsGoalResponse(
			BigDecimal goal,
			BigDecimal progress,
			int percent,
			BigDecimal headroom,
			boolean onTrack,
			String tip) {}

	public record TemplateItem(
			String code, String name, BigDecimal price, String billingPeriod, String categoryName, String blurb) {}

	public record RunwayResponse(
			BigDecimal monthlySpend,
			BigDecimal budget,
			BigDecimal dailyBurn,
			int daysLeft,
			String status,
			String tip) {}

	public record BenchmarkResponse(
			BigDecimal yourMonthly,
			int yourCount,
			BigDecimal peerMonthly,
			int peerCount,
			BigDecimal delta,
			int percentVsPeer,
			String verdict,
			String peerLabel,
			String tip) {}
}
