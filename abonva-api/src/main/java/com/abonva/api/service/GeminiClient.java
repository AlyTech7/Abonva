package com.abonva.api.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeminiClient {

	private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
	private static final Pattern TEXT_PATTERN = Pattern.compile("\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

	private final String apiKey;
	private final String model;
	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

	public GeminiClient(
			@Value("${abonva.ai.gemini.api-key:}") String apiKey,
			@Value("${abonva.ai.gemini.model:gemini-2.0-flash}") String model) {
		this.apiKey = apiKey == null ? "" : apiKey.trim();
		this.model = model;
	}

	public boolean isConfigured() {
		return !apiKey.isBlank();
	}

	public String generate(String system, String userPrompt) {
		if (!isConfigured()) {
			return null;
		}
		try {
			String prompt = escapeJson(system + "\n\n" + userPrompt);
			String payload = """
					{
					  "contents": [{
					    "parts": [{ "text": "%s" }]
					  }],
					  "generationConfig": {
					    "temperature": 0.4,
					    "maxOutputTokens": 512
					  }
					}
					""".formatted(prompt);

			String url = "https://generativelanguage.googleapis.com/v1beta/models/"
					+ model + ":generateContent";

			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.timeout(Duration.ofSeconds(20))
					.header("Content-Type", "application/json")
					.header("x-goog-api-key", apiKey)
					.POST(HttpRequest.BodyPublishers.ofString(payload))
					.build();

			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() >= 300) {
				log.warn("Gemini HTTP {}: {}", response.statusCode(), response.body());
				return null;
			}
			Matcher matcher = TEXT_PATTERN.matcher(response.body());
			if (!matcher.find()) {
				return null;
			}
			return unescapeJson(matcher.group(1)).trim();
		} catch (Exception ex) {
			log.warn("Gemini falló, usando fallback local: {}", ex.getMessage());
			return null;
		}
	}

	private static String escapeJson(String value) {
		return value
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\r", "\\r")
				.replace("\n", "\\n")
				.replace("\t", "\\t");
	}

	private static String unescapeJson(String value) {
		return value
				.replace("\\n", "\n")
				.replace("\\r", "\r")
				.replace("\\t", "\t")
				.replace("\\\"", "\"")
				.replace("\\\\", "\\");
	}
}
