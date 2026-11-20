package com.abonva.api.web;

import com.abonva.api.dto.DashboardDtos.AiChatRequest;
import com.abonva.api.dto.DashboardDtos.AiChatResponse;
import com.abonva.api.dto.DashboardDtos.AiRecommendResponse;
import com.abonva.api.dto.DashboardDtos.AlertItem;
import com.abonva.api.dto.DashboardDtos.AnomalyItem;
import com.abonva.api.dto.DashboardDtos.CalendarResponse;
import com.abonva.api.dto.DashboardDtos.CategoryShareResponse;
import com.abonva.api.dto.DashboardDtos.CrisisPlan;
import com.abonva.api.dto.DashboardDtos.DashboardResponse;
import com.abonva.api.dto.DashboardDtos.BenchmarkResponse;
import com.abonva.api.dto.DashboardDtos.DigestResponse;
import com.abonva.api.dto.DashboardDtos.HealthBreakdown;
import com.abonva.api.dto.DashboardDtos.InvoiceParseRequest;
import com.abonva.api.dto.DashboardDtos.ParsedInvoice;
import com.abonva.api.dto.DashboardDtos.RemindersResponse;
import com.abonva.api.dto.DashboardDtos.RenewalsResponse;
import com.abonva.api.dto.DashboardDtos.RunwayResponse;
import com.abonva.api.dto.DashboardDtos.SavingsGoalResponse;
import com.abonva.api.dto.DashboardDtos.SimulationRequest;
import com.abonva.api.dto.DashboardDtos.SimulationResponse;
import com.abonva.api.dto.DashboardDtos.TemplateItem;
import com.abonva.api.dto.DashboardDtos.WatchlistResponse;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.AiService;
import com.abonva.api.service.AlertService;
import com.abonva.api.service.AnalyticsService;
import com.abonva.api.service.AnomalyService;
import com.abonva.api.service.CalendarService;
import com.abonva.api.service.CatalogService;
import com.abonva.api.service.CrisisService;
import com.abonva.api.service.DashboardService;
import com.abonva.api.service.GeminiClient;
import com.abonva.api.service.IntelligenceService;
import com.abonva.api.service.InvoiceParseService;
import com.abonva.api.service.SimulationService;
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
				"service", "abonva-api",
				"ai", geminiClient.isConfigured() ? "gemini" : "local-fallback",
				"version", "1.2.0");
	}

	@GetMapping("/dashboard")
	public DashboardResponse dashboard(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return dashboardService.dashboard(principal.getId());
	}

	@GetMapping("/calendar")
	public CalendarResponse calendar(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
			@org.springframework.web.bind.annotation.RequestParam(required = false) Integer month) {
		return calendarService.month(principal.getId(), year, month);
	}

	@GetMapping("/health-breakdown")
	public HealthBreakdown healthBreakdown(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return calendarService.healthBreakdown(principal.getId());
	}

	@GetMapping("/analytics/renewals")
	public RenewalsResponse renewals(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "30") int days) {
		return analyticsService.renewals(principal.getId(), days);
	}

	@GetMapping("/analytics/categories")
	public CategoryShareResponse categories(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return analyticsService.categoryShare(principal.getId());
	}

	@GetMapping("/reminders")
	public RemindersResponse reminders(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return analyticsService.reminders(principal.getId());
	}

	@GetMapping("/digest")
	public DigestResponse digest(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return intelligenceService.digest(principal.getId());
	}

	@GetMapping("/watchlist")
	public WatchlistResponse watchlist(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return intelligenceService.watchlist(principal.getId());
	}

	@GetMapping("/savings-goal")
	public SavingsGoalResponse savingsGoal(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return intelligenceService.savingsGoal(principal.getId());
	}

	@GetMapping("/templates")
	public List<TemplateItem> templates() {
		return catalogService.templates();
	}

	@PostMapping("/templates/{code}/apply")
	public SubscriptionResponse applyTemplate(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @org.springframework.web.bind.annotation.PathVariable String code) {
		return catalogService.applyTemplate(principal.getId(), code);
	}

	@GetMapping("/runway")
	public RunwayResponse runway(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return catalogService.runway(principal.getId());
	}

	@GetMapping("/benchmark")
	public BenchmarkResponse benchmark(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return catalogService.benchmark(principal.getId());
	}

	@GetMapping("/anomalies")
	public List<AnomalyItem> anomalies(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return anomalyService.detect(principal.getId());
	}

	@GetMapping("/alerts")
	public List<AlertItem> alerts(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return alertService.upcomingAlerts(principal.getId());
	}

	@PostMapping("/crisis/plan")
	public CrisisPlan crisisPlan(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return crisisService.buildPlan(principal.getId());
	}

	@PostMapping("/ai/recommend-cuts")
	public AiRecommendResponse recommend(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return aiService.recommendCuts(principal.getId());
	}

	@PostMapping("/ai/chat")
	public AiChatResponse chat(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @Valid @RequestBody AiChatRequest request) {
		return aiService.chat(principal.getId(), request.message());
	}

	@PostMapping("/simulate/cancel")
	public SimulationResponse simulate(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @RequestBody SimulationRequest request) {
		return simulationService.simulateCancel(principal.getId(), request.subscriptionIds());
	}

	@PostMapping("/ai/parse-invoice")
	public ParsedInvoice parseInvoice(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @Valid @RequestBody InvoiceParseRequest request) {
		return invoiceParseService.parse(request.text());
	}
}
