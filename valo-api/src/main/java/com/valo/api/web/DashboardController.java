package com.valo.api.web;

import com.valo.api.dto.DashboardDtos.AiChatRequest;
import com.valo.api.dto.DashboardDtos.AiChatResponse;
import com.valo.api.dto.DashboardDtos.AiRecommendResponse;
import com.valo.api.dto.DashboardDtos.AlertItem;
import com.valo.api.dto.DashboardDtos.AnomalyItem;
import com.valo.api.dto.DashboardDtos.CalendarResponse;
import com.valo.api.dto.DashboardDtos.CategoryShareResponse;
import com.valo.api.dto.DashboardDtos.CrisisPlan;
import com.valo.api.dto.DashboardDtos.DashboardResponse;
import com.valo.api.dto.DashboardDtos.BenchmarkResponse;
import com.valo.api.dto.DashboardDtos.DigestResponse;
import com.valo.api.dto.DashboardDtos.HealthBreakdown;
import com.valo.api.dto.DashboardDtos.InvoiceParseRequest;
import com.valo.api.dto.DashboardDtos.ParsedInvoice;
import com.valo.api.dto.DashboardDtos.RemindersResponse;
import com.valo.api.dto.DashboardDtos.RenewalsResponse;
import com.valo.api.dto.DashboardDtos.RunwayResponse;
import com.valo.api.dto.DashboardDtos.SavingsGoalResponse;
import com.valo.api.dto.DashboardDtos.SimulationRequest;
import com.valo.api.dto.DashboardDtos.SimulationResponse;
import com.valo.api.dto.DashboardDtos.TemplateItem;
import com.valo.api.dto.DashboardDtos.WatchlistResponse;
import com.valo.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.valo.api.security.ValoUserPrincipal;
import com.valo.api.service.AiService;
import com.valo.api.service.AlertService;
import com.valo.api.service.AnalyticsService;
import com.valo.api.service.AnomalyService;
import com.valo.api.service.CalendarService;
import com.valo.api.service.CatalogService;
import com.valo.api.service.CrisisService;
import com.valo.api.service.DashboardService;
import com.valo.api.service.GeminiClient;
import com.valo.api.service.IntelligenceService;
import com.valo.api.service.InvoiceParseService;
import com.valo.api.service.SimulationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {

	private final DashboardService dashboardService;
	private final AiService aiService;
	private final AnomalyService anomalyService;
	private final SimulationService simulationService;
	private final InvoiceParseService invoiceParseService;
	private final GeminiClient geminiClient;
	private final CrisisService crisisService;
	private final AlertService alertService;
	private final CalendarService calendarService;
	private final AnalyticsService analyticsService;
	private final IntelligenceService intelligenceService;
	private final CatalogService catalogService;

	public DashboardController(
			DashboardService dashboardService,
			AiService aiService,
			AnomalyService anomalyService,
			SimulationService simulationService,
			InvoiceParseService invoiceParseService,
			GeminiClient geminiClient,
			CrisisService crisisService,
			AlertService alertService,
			CalendarService calendarService,
			AnalyticsService analyticsService,
			IntelligenceService intelligenceService,
			CatalogService catalogService) {
		this.dashboardService = dashboardService;
		this.aiService = aiService;
		this.anomalyService = anomalyService;
		this.simulationService = simulationService;
		this.invoiceParseService = invoiceParseService;
		this.geminiClient = geminiClient;
		this.crisisService = crisisService;
		this.alertService = alertService;
		this.calendarService = calendarService;
		this.analyticsService = analyticsService;
		this.intelligenceService = intelligenceService;
		this.catalogService = catalogService;
	}

	@GetMapping("/health")
	public Map<String, Object> health() {
		return Map.of(
				"status", "UP",
				"service", "valo-api",
				"ai", geminiClient.isConfigured() ? "gemini" : "local-fallback",
				"version", "1.2.0");
	}

	@GetMapping("/dashboard")
	public DashboardResponse dashboard(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return dashboardService.dashboard(principal.getId());
	}

	@GetMapping("/calendar")
	public CalendarResponse calendar(
			@AuthenticationPrincipal ValoUserPrincipal principal,
			@org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
			@org.springframework.web.bind.annotation.RequestParam(required = false) Integer month) {
		return calendarService.month(principal.getId(), year, month);
	}

	@GetMapping("/health-breakdown")
	public HealthBreakdown healthBreakdown(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return calendarService.healthBreakdown(principal.getId());
	}

	@GetMapping("/analytics/renewals")
	public RenewalsResponse renewals(
			@AuthenticationPrincipal ValoUserPrincipal principal,
			@org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "30") int days) {
		return analyticsService.renewals(principal.getId(), days);
	}

	@GetMapping("/analytics/categories")
	public CategoryShareResponse categories(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return analyticsService.categoryShare(principal.getId());
	}

	@GetMapping("/reminders")
	public RemindersResponse reminders(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return analyticsService.reminders(principal.getId());
	}

	@GetMapping("/digest")
	public DigestResponse digest(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return intelligenceService.digest(principal.getId());
	}

	@GetMapping("/watchlist")
	public WatchlistResponse watchlist(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return intelligenceService.watchlist(principal.getId());
	}

	@GetMapping("/savings-goal")
	public SavingsGoalResponse savingsGoal(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return intelligenceService.savingsGoal(principal.getId());
	}

	@GetMapping("/templates")
	public List<TemplateItem> templates() {
		return catalogService.templates();
	}

	@PostMapping("/templates/{code}/apply")
	public SubscriptionResponse applyTemplate(
			@AuthenticationPrincipal ValoUserPrincipal principal, @org.springframework.web.bind.annotation.PathVariable String code) {
		return catalogService.applyTemplate(principal.getId(), code);
	}

	@GetMapping("/runway")
	public RunwayResponse runway(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return catalogService.runway(principal.getId());
	}

	@GetMapping("/benchmark")
	public BenchmarkResponse benchmark(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return catalogService.benchmark(principal.getId());
	}

	@GetMapping("/anomalies")
	public List<AnomalyItem> anomalies(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return anomalyService.detect(principal.getId());
	}

	@GetMapping("/alerts")
	public List<AlertItem> alerts(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return alertService.upcomingAlerts(principal.getId());
	}

	@PostMapping("/crisis/plan")
	public CrisisPlan crisisPlan(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return crisisService.buildPlan(principal.getId());
	}

	@PostMapping("/ai/recommend-cuts")
	public AiRecommendResponse recommend(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return aiService.recommendCuts(principal.getId());
	}

	@PostMapping("/ai/chat")
	public AiChatResponse chat(
			@AuthenticationPrincipal ValoUserPrincipal principal, @Valid @RequestBody AiChatRequest request) {
		return aiService.chat(principal.getId(), request.message());
	}

	@PostMapping("/simulate/cancel")
	public SimulationResponse simulate(
			@AuthenticationPrincipal ValoUserPrincipal principal, @RequestBody SimulationRequest request) {
		return simulationService.simulateCancel(principal.getId(), request.subscriptionIds());
	}

	@PostMapping("/ai/parse-invoice")
	public ParsedInvoice parseInvoice(
			@AuthenticationPrincipal ValoUserPrincipal principal, @Valid @RequestBody InvoiceParseRequest request) {
		return invoiceParseService.parse(request.text());
	}
}
