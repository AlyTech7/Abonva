package com.abonva.api.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LoginRateLimiter {

	private final int maxIpAttempts;
	private final long baseDelayMs;
	private final long maxDelayMs;
	private final Cache<String, AtomicInteger> attempts;

	public LoginRateLimiter(
			@Value("${abonva.auth.login.max-attempts:8}") int maxIpAttempts,
			@Value("${abonva.auth.login.window-seconds:300}") long windowSeconds,
			@Value("${abonva.auth.login.cache-max-size:10000}") long cacheMaxSize,
			@Value("${abonva.auth.login.email-base-delay-ms:200}") long baseDelayMs,
			@Value("${abonva.auth.login.email-max-delay-ms:5000}") long maxDelayMs) {
		this.maxIpAttempts = maxIpAttempts;
		this.baseDelayMs = Math.max(0, baseDelayMs);
		this.maxDelayMs = Math.max(this.baseDelayMs, maxDelayMs);
		this.attempts = Caffeine.newBuilder()
				.maximumSize(cacheMaxSize)
				.expireAfterWrite(Duration.ofSeconds(Math.max(1, windowSeconds)))
				.build();
	}

	public void check(String email, String clientIp) {
		assertIpUnderLimit(clientIp);
		assertEmailBackoff(email);
	}

	public void recordFailure(String email, String clientIp) {
		bump(emailKey(email));
		bump(ipKey(clientIp));
	}

	/** Tras login correcto: limpia solo el email. La IP sigue acumulando abusos. */
	public void resetEmail(String email) {
		attempts.invalidate(emailKey(email));
	}

	/** @deprecated usar {@link #resetEmail(String)} */
	@Deprecated
	public void reset(String email, String clientIp) {
		resetEmail(email);
	}

	public void check(String email) {
		check(email, "unknown");
	}

	public void recordFailure(String email) {
		recordFailure(email, "unknown");
	}

	public void reset(String email) {
		resetEmail(email);
	}

	private void assertIpUnderLimit(String clientIp) {
		AtomicInteger count = attempts.getIfPresent(ipKey(clientIp));
		if (count != null && count.get() >= maxIpAttempts) {
			throw new ResponseStatusException(
					HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de login. Espera un momento.");
		}
	}

	/**
	 * En lugar de bloquear el hilo con sleep, responde 429 con el tiempo de espera
	 * para que el cliente muestre "espera X segundos".
	 */
	private void assertEmailBackoff(String email) {
		AtomicInteger count = attempts.getIfPresent(emailKey(email));
		if (count == null || count.get() <= 0 || baseDelayMs <= 0) {
			return;
		}
		int failures = count.get();
		long delayMs = Math.min(maxDelayMs, baseDelayMs * (1L << Math.min(failures - 1, 8)));
		long seconds = Math.max(1, (delayMs + 999) / 1000);
		throw new ResponseStatusException(
				HttpStatus.TOO_MANY_REQUESTS,
				"Espera " + seconds + " segundos antes de reintentar");
	}

	private void bump(String key) {
		attempts.asMap().compute(key, (k, existing) -> {
			if (existing == null) {
				return new AtomicInteger(1);
			}
			existing.incrementAndGet();
			return existing;
		});
	}

	private static String emailKey(String email) {
		return "email:" + (email == null ? "" : email.trim().toLowerCase());
	}

	private static String ipKey(String ip) {
		return "ip:" + (ip == null || ip.isBlank() ? "unknown" : ip.trim());
	}
}
