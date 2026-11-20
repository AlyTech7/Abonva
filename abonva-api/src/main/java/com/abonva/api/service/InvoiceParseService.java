package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.dto.DashboardDtos.ParsedInvoice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InvoiceParseService {

	private static final Pattern PRICE = Pattern.compile("(\\d+[.,]\\d{2})\\s*€|EUR\\s*(\\d+[.,]\\d{2})|(\\d+[.,]\\d{2})\\s*EUR", Pattern.CASE_INSENSITIVE);
	private static final Pattern DATE = Pattern.compile("(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})|(\\d{4}-\\d{2}-\\d{2})");

	public ParsedInvoice parse(String rawText) {
		if (rawText == null || rawText.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto de factura vacío");
		}
		String text = rawText.trim();
		String lower = text.toLowerCase(Locale.ROOT);

		String name = detectName(lower, text);
		BigDecimal price = detectPrice(text);
		BillingPeriod period = lower.contains("anual") || lower.contains("year")
				? BillingPeriod.YEARLY
				: lower.contains("trimestre") || lower.contains("quarter")
						? BillingPeriod.QUARTERLY
						: BillingPeriod.MONTHLY;
		LocalDate next = detectDate(text);
		String categoryHint = detectCategory(lower);
		double confidence = 0.55;
		if (price != null) confidence += 0.2;
		if (next != null) confidence += 0.15;
		if (!"Servicio detectado".equals(name)) confidence += 0.1;

		return new ParsedInvoice(
				name,
				price == null ? new BigDecimal("9.99") : price,
				period.name(),
				next == null ? LocalDate.now().plusDays(7) : next,
				categoryHint,
				Math.min(confidence, 0.98));
	}

	private String detectName(String lower, String original) {
		String[] known = {"netflix", "spotify", "disney", "adobe", "icloud", "youtube", "amazon prime", "chatgpt", "notion"};
		for (String k : known) {
			if (lower.contains(k)) {
				return switch (k) {
					case "disney" -> "Disney+";
					case "amazon prime" -> "Amazon Prime";
					case "chatgpt" -> "ChatGPT Plus";
					case "youtube" -> "YouTube Premium";
					case "icloud" -> "iCloud";
					default -> Character.toUpperCase(k.charAt(0)) + k.substring(1);
				};
			}
		}
		String firstLine = original.lines().findFirst().orElse("Servicio detectado").trim();
		return firstLine.length() > 40 ? firstLine.substring(0, 40) : firstLine;
	}

	private BigDecimal detectPrice(String text) {
		Matcher m = PRICE.matcher(text);
		if (m.find()) {
			String raw = m.group(1) != null ? m.group(1) : m.group(2) != null ? m.group(2) : m.group(3);
			return new BigDecimal(raw.replace(',', '.'));
		}
		return null;
	}

	private LocalDate detectDate(String text) {
		Matcher m = DATE.matcher(text);
		if (!m.find()) {
			return null;
		}
		String raw = m.group(1) != null ? m.group(1) : m.group(2);
		try {
			if (raw.contains("-") && raw.length() == 10) {
				return LocalDate.parse(raw);
			}
			String[] parts = raw.split("[/-]");
			int d = Integer.parseInt(parts[0]);
			int mo = Integer.parseInt(parts[1]);
			int y = Integer.parseInt(parts[2]);
			if (y < 100) y += 2000;
			return LocalDate.of(y, mo, d);
		} catch (Exception ex) {
			return null;
		}
	}

	private String detectCategory(String lower) {
		if (lower.contains("netflix") || lower.contains("disney") || lower.contains("youtube") || lower.contains("prime video")) {
			return "Streaming";
		}
		if (lower.contains("spotify") || lower.contains("music")) {
			return "Música";
		}
		if (lower.contains("icloud") || lower.contains("dropbox") || lower.contains("drive")) {
			return "Cloud";
		}
		if (lower.contains("adobe") || lower.contains("notion") || lower.contains("chatgpt")) {
			return "Productividad";
		}
		return "Hogar";
	}
}
