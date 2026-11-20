package com.valo.api.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LoginRateLimiter {

	private final int maxAttempts;
	private final long windowSeconds;
	private final Map<String, AttemptWindow> windows = new ConcurrentHashMap<>();

	public LoginRateLimiter(
			@Value("${valo.auth.login.max-attempts:8}") int maxAttempts,
			@Value("${valo.auth.login.window-seconds:300}") long windowSeconds) {
		this.maxAttempts = maxAttempts;
		this.windowSeconds = windowSeconds;
	}

	public void check(String email) {
		String key = normalize(email);
		AttemptWindow window = windows.compute(key, (k, existing) -> {
			Instant now = Instant.now();
			if (existing == null || existing.resetAt.isBefore(now)) {
				return new AttemptWindow(now.plusSeconds(windowSeconds), new AtomicInteger(0));
			}
			return existing;
		});
		if (window.count.get() >= maxAttempts) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de login. Espera un momento.");
		}
	}

	public void recordFailure(String email) {
		String key = normalize(email);
		windows.compute(key, (k, existing) -> {
			Instant now = Instant.now();
			if (existing == null || existing.resetAt.isBefore(now)) {
				AttemptWindow fresh = new AttemptWindow(now.plusSeconds(windowSeconds), new AtomicInteger(1));
				return fresh;
			}
			existing.count.incrementAndGet();
			return existing;
		});
	}

	public void reset(String email) {
		windows.remove(normalize(email));
	}

	private static String normalize(String email) {
		return email == null ? "" : email.trim().toLowerCase();
	}

	private record AttemptWindow(Instant resetAt, AtomicInteger count) {}
}
