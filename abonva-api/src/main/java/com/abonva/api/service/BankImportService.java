package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Category;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.abonva.api.repository.CategoryRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BankImportService {

	private static final Pattern AMOUNT = Pattern.compile("(-?\\d+[.,]\\d{2})");
	private static final List<DateTimeFormatter> DATES = List.of(
			DateTimeFormatter.ISO_LOCAL_DATE,
			DateTimeFormatter.ofPattern("dd/MM/yyyy"),
			DateTimeFormatter.ofPattern("dd-MM-yyyy"),
			DateTimeFormatter.ofPattern("d/M/yyyy"));

	private final int maxCsvChars;
	private final SubscriptionRepository subscriptions;
	private final UserAccountRepository users;
	private final CategoryRepository categories;
	private final SubscriptionService subscriptionService;
	private final ActivityService activityService;

	public BankImportService(
			@org.springframework.beans.factory.annotation.Value("${abonva.import.csv.max-chars:200000}") int maxCsvChars,
			SubscriptionRepository subscriptions,
			UserAccountRepository users,
			CategoryRepository categories,
			SubscriptionService subscriptionService,
			ActivityService activityService) {
		this.maxCsvChars = maxCsvChars;
		this.subscriptions = subscriptions;
		this.users = users;
		this.categories = categories;
		this.subscriptionService = subscriptionService;
		this.activityService = activityService;
	}

	public List<DetectedRecurring> preview(String csvText) {
		String csv = requireCsv(csvText);
		List<Tx> txs = parseLines(csv);
		return detect(txs);
	}

	private String requireCsv(String csvText) {
		if (csvText == null || csvText.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV vacío");
		}
		if (csvText.length() > maxCsvChars) {
			throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
					"CSV demasiado grande (máx " + maxCsvChars + " caracteres)");
		}
		return csvText;
	}

	@Transactional
	public List<SubscriptionResponse> importRecurring(Long userId, String csvText, boolean dryRun) {
		List<DetectedRecurring> found = preview(csvText);
		if (dryRun) {
			return List.of();
		}
		UserAccount user = users.findById(userId).orElseThrow();
		List<String> existing = subscriptions.findByUserIdOrderByNextBillingDateAsc(userId).stream()
				.map(s -> s.getName().toLowerCase(Locale.ROOT))
				.toList();
		Category fallback = categories.findByNameIgnoreCase("Hogar").orElse(null);
		List<SubscriptionResponse> created = new ArrayList<>();
		for (DetectedRecurring d : found) {
			if (existing.contains(d.merchant().toLowerCase(Locale.ROOT))) {
				continue;
			}
			Subscription sub = new Subscription();
			sub.setUser(user);
			sub.setName(d.merchant());
			sub.setPrice(d.typicalAmount());
			sub.setBillingPeriod(BillingPeriod.MONTHLY);
			sub.setNextBillingDate(d.nextLikelyDate());
			sub.setCategory(fallback);
			sub.setStatus(SubscriptionStatus.ACTIVE);
			sub.setNotes("Importado desde extracto bancario (" + d.occurrences() + " cobros)");
			subscriptions.save(sub);
			created.add(subscriptionService.get(userId, sub.getId()));
		}
		activityService.log(userId, "BANK_IMPORT", "Importadas " + created.size() + " suscripciones desde CSV");
		return created;
	}

	private List<Tx> parseLines(String csvText) {
		List<Tx> out = new ArrayList<>();
		String[] lines = csvText.replace("\r\n", "\n").replace('\r', '\n').split("\n");
		for (String raw : lines) {
			String line = raw.trim();
			if (line.isEmpty() || line.toLowerCase(Locale.ROOT).startsWith("fecha")
					|| line.toLowerCase(Locale.ROOT).startsWith("date")) {
				continue;
			}
			// ; o tab: decimal con coma. CSV USA: decimal con punto.
			String[] parts = line.contains(";") || line.contains("\t")
					? line.split("[;\\t]")
					: line.split(",");
			if (parts.length < 2) {
				continue;
			}
			LocalDate date = parseDate(parts[0].trim());
			BigDecimal amount = null;
			StringBuilder desc = new StringBuilder();
			for (int i = 1; i < parts.length; i++) {
				String p = parts[i].trim().replace("\"", "");
				Matcher m = AMOUNT.matcher(p.replace(" ", ""));
				if (amount == null && m.find()) {
					amount = new BigDecimal(m.group(1).replace(',', '.')).abs().setScale(2, RoundingMode.HALF_UP);
				} else if (!p.isBlank()) {
					if (!desc.isEmpty()) {
						desc.append(' ');
					}
					desc.append(p);
				}
			}
			if (date == null || amount == null || amount.signum() == 0 || desc.isEmpty()) {
				continue;
			}
			out.add(new Tx(date, normalizeMerchant(desc.toString()), amount));
		}
		return out;
	}

	private List<DetectedRecurring> detect(List<Tx> txs) {
		Map<String, List<Tx>> byMerchant = new LinkedHashMap<>();
		for (Tx tx : txs) {
			byMerchant.computeIfAbsent(tx.merchant(), k -> new ArrayList<>()).add(tx);
		}
		List<DetectedRecurring> result = new ArrayList<>();
		for (Map.Entry<String, List<Tx>> e : byMerchant.entrySet()) {
			List<Tx> list = e.getValue();
			if (list.size() < 2) {
				continue;
			}
			Map<BigDecimal, Integer> amountFreq = new HashMap<>();
			for (Tx t : list) {
				amountFreq.merge(t.amount(), 1, Integer::sum);
			}
			BigDecimal typical = amountFreq.entrySet().stream()
					.max(Map.Entry.comparingByValue())
					.map(Map.Entry::getKey)
					.orElse(list.getFirst().amount());
			list.sort((a, b) -> a.date().compareTo(b.date()));
			LocalDate last = list.getLast().date();
			LocalDate next = last.plusMonths(1);
			result.add(new DetectedRecurring(e.getKey(), typical, list.size(), last, next));
		}
		result.sort((a, b) -> Integer.compare(b.occurrences(), a.occurrences()));
		return result;
	}

	private static String normalizeMerchant(String raw) {
		String cleaned = raw
				.replaceAll("(?i)\\b(pago|compra|recibo|adeudo|sepa|card|visa|mastercard)\\b", " ")
				.replaceAll("\\s+", " ")
				.trim();
		if (cleaned.length() > 60) {
			cleaned = cleaned.substring(0, 60).trim();
		}
		if (cleaned.isBlank()) {
			return "Cobro recurrente";
		}
		return cleaned.substring(0, 1).toUpperCase(Locale.ROOT) + cleaned.substring(1);
	}

	private static LocalDate parseDate(String value) {
		for (DateTimeFormatter f : DATES) {
			try {
				return LocalDate.parse(value, f);
			} catch (DateTimeParseException ignored) {
				// try next
			}
		}
		return null;
	}

	public record DetectedRecurring(
			String merchant,
			BigDecimal typicalAmount,
			int occurrences,
			LocalDate lastSeen,
			LocalDate nextLikelyDate) {}

	private record Tx(LocalDate date, String merchant, BigDecimal amount) {}
}
