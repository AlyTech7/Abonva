package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.BenchmarkResponse;
import com.abonva.api.dto.DashboardDtos.RunwayResponse;
import com.abonva.api.dto.DashboardDtos.TemplateItem;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionRequest;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.abonva.api.repository.CategoryRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogService {

	private static final List<TemplateItem> TEMPLATES = List.of(
			new TemplateItem("netflix", "Netflix", new BigDecimal("15.99"), "MONTHLY", "Streaming", "Serie/cine"),
			new TemplateItem("spotify", "Spotify", new BigDecimal("10.99"), "MONTHLY", "Música", "Música y podcasts"),
			new TemplateItem("disney", "Disney+", new BigDecimal("8.99"), "MONTHLY", "Streaming", "Familia/cine"),
			new TemplateItem("youtube", "YouTube Premium", new BigDecimal("11.99"), "MONTHLY", "Streaming", "Sin anuncios"),
			new TemplateItem("icloud", "iCloud+", new BigDecimal("2.99"), "MONTHLY", "Cloud", "Almacenamiento"),
			new TemplateItem("chatgpt", "ChatGPT Plus", new BigDecimal("20.00"), "MONTHLY", "Productividad", "IA"),
			new TemplateItem("adobe", "Adobe CC", new BigDecimal("59.99"), "MONTHLY", "Productividad", "Creativos"),
			new TemplateItem("gym", "Gimnasio", new BigDecimal("29.90"), "MONTHLY", "Salud", "Deporte"),
			new TemplateItem("notion", "Notion Plus", new BigDecimal("10.00"), "MONTHLY", "Productividad", "Notas"),
			new TemplateItem("prime", "Amazon Prime", new BigDecimal("49.90"), "YEARLY", "Streaming", "Anual"));

	private final CategoryRepository categories;
	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;
	private final SubscriptionService subscriptionService;
	private final ActivityService activityService;

	public CatalogService(
			CategoryRepository categories,
			SubscriptionRepository subscriptions,
			UserPreferencesRepository preferences,
			SubscriptionService subscriptionService,
			ActivityService activityService) {
		this.categories = categories;
		this.subscriptions = subscriptions;
		this.preferences = preferences;
		this.subscriptionService = subscriptionService;
		this.activityService = activityService;
	}

	public List<TemplateItem> templates() {
		return TEMPLATES;
	}

	@Transactional
	public SubscriptionResponse applyTemplate(Long userId, String code) {
		TemplateItem tpl = TEMPLATES.stream()
				.filter(t -> t.code().equalsIgnoreCase(code))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plantilla no encontrada"));

		Long categoryId = categories.findByNameIgnoreCase(tpl.categoryName()).map(c -> c.getId()).orElse(null);
		SubscriptionResponse created = subscriptionService.create(
				userId,
				new SubscriptionRequest(
						tpl.name(),
						tpl.price(),
						BillingPeriod.valueOf(tpl.billingPeriod()),
						LocalDate.now().plusDays(7),
						categoryId,
						null,
						null,
						null,
						SubscriptionStatus.ACTIVE,
						"Alta desde plantilla " + tpl.code()));
		activityService.log(userId, "TEMPLATE_APPLY", "Plantilla: " + tpl.name());
		return created;
	}

	public RunwayResponse runway(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		BigDecimal budget = preferences.findByUserId(userId)
				.map(p -> p.getMonthlyBudget())
				.orElse(new BigDecimal("200.00"));
		BigDecimal dailyBurn = monthly.divide(new BigDecimal("30"), 4, RoundingMode.HALF_UP);
		int daysLeft;
		String status;
		String tip;
		if (monthly.compareTo(budget) > 0) {
			daysLeft = 0;
			status = "OVER";
			tip = "Ya superas el tope: runway agotado. Activa crisis o pausa ocio.";
		} else if (dailyBurn.compareTo(BigDecimal.ZERO) == 0) {
			daysLeft = 999;
			status = "SAFE";
			tip = "Sin burn: runway indefinido este mes.";
		} else {
			daysLeft = budget.subtract(monthly)
					.divide(dailyBurn, 0, RoundingMode.DOWN)
					.intValue();
			daysLeft = Math.max(0, Math.min(daysLeft, 365));
			if (daysLeft >= 20) {
				status = "SAFE";
				tip = "Runway holgado: " + daysLeft + " días de margen relativo.";
			} else if (daysLeft >= 7) {
				status = "WATCH";
				tip = "Runway medio: vigila cobros de la próxima semana.";
			} else {
				status = "TIGHT";
				tip = "Runway corto: " + daysLeft + " días antes de presión de presupuesto.";
			}
		}
		return new RunwayResponse(monthly, budget, dailyBurn.setScale(2, RoundingMode.HALF_UP), daysLeft, status, tip);
	}

	public BenchmarkResponse benchmark(Long userId) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		int count = active.size();

		// Peer reference for demo (perfil hogar ES joven ~25-35)
		BigDecimal peerMonthly = new BigDecimal("95.00");
		int peerCount = 6;
		BigDecimal delta = monthly.subtract(peerMonthly).setScale(2, RoundingMode.HALF_UP);
		int percentVsPeer = peerMonthly.compareTo(BigDecimal.ZERO) == 0
				? 0
				: monthly.multiply(new BigDecimal("100")).divide(peerMonthly, 0, RoundingMode.HALF_UP).intValue();

		String verdict;
		String tip;
		if (percentVsPeer <= 90) {
			verdict = "POR_DEBAJO";
			tip = "Estás por debajo del peer hogar: buen control relativo.";
		} else if (percentVsPeer <= 115) {
			verdict = "EN_RANGO";
			tip = "En rango peer (±15%). Revisa streaming si quieres ganar margen.";
		} else {
			verdict = "POR_ENCIMA";
			tip = "Por encima del peer: " + delta + " EUR/mes de sobrecoste vs referencia.";
		}

		return new BenchmarkResponse(
				monthly,
				count,
				peerMonthly,
				peerCount,
				delta,
				percentVsPeer,
				verdict,
				"Peer: hogar ES 25-35 (referencia demo)",
				tip);
	}
}
