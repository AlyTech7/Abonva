package com.abonva.api.service;

import com.abonva.api.domain.AiInteraction;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.DashboardDtos.AiChatResponse;
import com.abonva.api.dto.DashboardDtos.AiRecommendResponse;
import com.abonva.api.dto.DashboardDtos.CutRecommendation;
import com.abonva.api.repository.AiInteractionRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiService {

	private final SubscriptionRepository subscriptions;
	private final AiInteractionRepository interactions;
	private final UserAccountRepository users;
	private final UserPreferencesRepository preferences;
	private final GeminiClient gemini;
	private final boolean enabled;

	public AiService(
			SubscriptionRepository subscriptions,
			AiInteractionRepository interactions,
			UserAccountRepository users,
			UserPreferencesRepository preferences,
			GeminiClient gemini,
			@Value("${abonva.ai.enabled:true}") boolean enabled) {
		this.subscriptions = subscriptions;
		this.interactions = interactions;
		this.users = users;
		this.preferences = preferences;
		this.gemini = gemini;
		this.enabled = enabled;
	}

	private boolean mayCallGemini(Long userId) {
		return enabled
				&& gemini.isConfigured()
				&& preferences.findByUserId(userId).map(p -> p.isAiConsent()).orElse(false);
	}

	@Transactional
	public AiRecommendResponse recommendCuts(Long userId) {
		return recommendCuts(userId, true);
	}

	/** @param allowGemini si false, solo heurística local (evita doble llamada desde chat). */
	@Transactional
	public AiRecommendResponse recommendCuts(Long userId, boolean allowGemini) {
		List<Subscription> active = activeSubs(userId);
		List<CutRecommendation> localCuts = buildLocalCuts(active);
		BigDecimal saving = localCuts.stream()
				.map(CutRecommendation::monthlySaving)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		String summary = "He analizado tu radar de cobros. Si aplicas estos 3 cortes, recuperas "
				+ saving + " EUR/mes sin tocar lo esencial.";
		String engine = "local";

		if (allowGemini && mayCallGemini(userId)) {
			String context = contextBlock(active);
			String geminiText = gemini.generate(
					"Eres Abonva, copiloto financiero de suscripciones. Responde en español, breve y accionable.",
					"Con este contexto, resume en 2 frases qué cortar y por qué:\n" + context + "\nCandidatos: "
							+ localCuts.stream().map(CutRecommendation::name).collect(Collectors.joining(", ")));
			if (geminiText != null && !geminiText.isBlank()) {
				summary = geminiText.trim();
				engine = "hybrid";
			}
		}

		persist(userId, "RECOMMEND", "recomendar-recortes", summary);
		return new AiRecommendResponse(localCuts, summary, saving, engine);
	}

	@Transactional
	public AiChatResponse chat(Long userId, String message) {
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));
		BigDecimal monthly = active.stream()
				.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		String engine = "local";
		String reply = null;

		if (mayCallGemini(userId)) {
			String geminiText = gemini.generate(
					"Eres Abonva, copiloto de gastos recurrentes. Responde en español en máximo 80 palabras. Sé concreto con euros.",
					"Contexto del usuario:\n" + contextBlock(active) + "\nGasto mensual estimado: " + monthly
							+ " EUR\nPregunta: " + message);
			if (geminiText != null && !geminiText.isBlank()) {
				reply = geminiText.trim();
				engine = "gemini";
			}
		}

		if (reply == null) {
			reply = localChat(userId, message, active, monthly);
		}

		persist(userId, "CHAT", message, reply);
		return new AiChatResponse(reply, engine);
	}

	private String localChat(Long userId, String message, List<Subscription> active, BigDecimal monthly) {
		String lower = message == null ? "" : message.toLowerCase(Locale.ROOT);
		if (lower.contains("mes") || lower.contains("pago") || lower.contains("gasto")) {
			return "Este mes tu gasto recurrente estimado es " + monthly
					+ " EUR repartido en " + active.size()
					+ " servicios activos. Los próximos cobros están en tu timeline.";
		}
		if (lower.contains("cort") || lower.contains("cancel") || lower.contains("ahor")) {
			AiRecommendResponse rec = recommendCuts(userId, false);
			return rec.summary() + " Prioriza: "
					+ rec.cuts().stream().map(CutRecommendation::name).collect(Collectors.joining(", ")) + ".";
		}
		if (lower.contains("streaming") || lower.contains("netflix") || lower.contains("spotify")) {
			BigDecimal streaming = active.stream()
					.filter(s -> s.getCategory() != null && s.getCategory().getName().equalsIgnoreCase("Streaming"))
					.map(s -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			return "En Streaming estás a " + streaming.setScale(2, RoundingMode.HALF_UP)
					+ " EUR/mes. Si hay solape de catálogo, corta el que menos uses primero.";
		}
		return "Soy el copiloto de Abonva. Puedes preguntarme por tu gasto del mes, streaming o qué cancelar. "
				+ "Ahora mismo controlas " + active.size() + " suscripciones (" + monthly + " EUR/mes).";
	}

	private List<Subscription> activeSubs(Long userId) {
		return subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL));
	}

	private List<CutRecommendation> buildLocalCuts(List<Subscription> active) {
		return active.stream()
				.sorted(Comparator.comparing((Subscription s) -> MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod()))
						.reversed())
				.limit(5)
				.map(s -> {
					BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
					String category = s.getCategory() != null ? s.getCategory().getName() : "General";
					String reason = buildReason(s, category, monthly);
					int priority = monthly.compareTo(new BigDecimal("20")) >= 0
							? 1
							: monthly.compareTo(new BigDecimal("10")) >= 0 ? 2 : 3;
					return new CutRecommendation(s.getId(), s.getName(), monthly, reason, priority);
				})
				.sorted(Comparator.comparingInt(CutRecommendation::priority))
				.limit(3)
				.toList();
	}

	private String contextBlock(List<Subscription> active) {
		return active.stream()
				.map(s -> "- " + s.getName() + " | " + MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod())
						+ " EUR/mes | " + (s.getCategory() != null ? s.getCategory().getName() : "N/A")
						+ " | " + s.getStatus())
				.collect(Collectors.joining("\n"));
	}

	private String buildReason(Subscription s, String category, BigDecimal monthly) {
		if (s.getStatus() == SubscriptionStatus.TRIAL) {
			return "Está en prueba: fácilmente convertirá a cobro real (" + monthly + " EUR/mes).";
		}
		if ("Streaming".equalsIgnoreCase(category) && monthly.compareTo(new BigDecimal("10")) >= 0) {
			return "Streaming caro y sustituible: alto ahorro con bajo dolor.";
		}
		if ("Productividad".equalsIgnoreCase(category)) {
			return "Herramienta cara: revisa si hay plan anual o alternativa.";
		}
		return "Alto impacto mensual (" + monthly + " EUR). Buen candidato a recorte o pausa.";
	}

	private void persist(Long userId, String kind, String prompt, String response) {
		UserAccount user = users.findById(userId).orElseThrow();
		AiInteraction interaction = new AiInteraction();
		interaction.setUser(user);
		interaction.setKind(kind);
		interaction.setPrompt(prompt == null ? "" : prompt.substring(0, Math.min(prompt.length(), 2000)));
		interaction.setResponse(response.substring(0, Math.min(response.length(), 4000)));
		interactions.save(interaction);
	}
}
