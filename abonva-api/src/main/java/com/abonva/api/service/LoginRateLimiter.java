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
	private final Cache<String, AtomicInteger> ipAttempts;
	private final Cache<String, EmailAttempt> emailAttempts;

	public LoginRateLimiter(
			@Value("${abonva.auth.login.max-attempts:8}") int maxIpAttempts,
			@Value("${abonva.auth.login.window-seconds:300}") long windowSeconds,
			@Value("${abonva.auth.login.cache-max-size:10000}") long cacheMaxSize,
			@Value("${abonva.auth.login.email-base-delay-ms:200}") long baseDelayMs,
			@Value("${abonva.auth.login.email-max-delay-ms:5000}") long maxDelayMs) {
		this.maxIpAttempts = maxIpAttempts;
		this.baseDelayMs = Math.max(0, baseDelayMs);
		this.maxDelayMs = Math.max(this.baseDelayMs, maxDelayMs);
		Duration ttl = Duration.ofSeconds(Math.max(1, windowSeconds));
		this.ipAttempts = Caffeine.newBuilder().maximumSize(cacheMaxSize).expireAfterWrite(ttl).build();
		this.emailAttempts = Caffeine.newBuilder().maximumSize(cacheMaxSize).expireAfterWrite(ttl).build();
	}

	public void check(String email, String clientIp) {
		assertIpUnderLimit(clientIp);
		assertEmailBackoff(email);
	}

	public void recordFailure(String email, String clientIp) {
		bumpIp(clientIp);
		bumpEmail(email);
	}

	/** Tras login correcto: limpia solo el email. La IP sigue acumulando abusos. */
	public void resetEmail(String email) {
		emailAttempts.invalidate(emailKey(email));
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
		AtomicInteger count = ipAttempts.getIfPresent(ipKey(clientIp));
		if (count != null && count.get() >= maxIpAttempts) {
			throw new ResponseStatusException(
					HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de login. Espera un momento.");
		}
	}

	/**
	 * Bloquea reintentos solo hasta {@code blockedUntilMs}. El mensaje de espera
	 * coincide con el tiempo real restante.
	 */
	private void assertEmailBackoff(String email) {
		if (baseDelayMs <= 0) {
			return;
		}
		EmailAttempt attempt = emailAttempts.getIfPresent(emailKey(email));
		if (attempt == null) {
			return;
		}
		long now = System.currentTimeMillis();
		if (now >= attempt.blockedUntilMs) {
			return;
		}
		long seconds = Math.max(1, (attempt.blockedUntilMs - now + 999) / 1000);
		throw new ResponseStatusException(
				HttpStatus.TOO_MANY_REQUESTS,
				"Espera " + seconds + " segundos antes de reintentar");
	}

	private void bumpIp(String clientIp) {
		ipAttempts.asMap().compute(ipKey(clientIp), (k, existing) -> {
			if (existing == null) {
				return new AtomicInteger(1);
			}
			existing.incrementAndGet();
			return existing;
		});
	}

	private void bumpEmail(String email) {
		String key = emailKey(email);
		emailAttempts.asMap().compute(key, (k, existing) -> {
			int failures = existing == null ? 1 : existing.failures + 1;
			long delayMs = Math.min(maxDelayMs, baseDelayMs * (1L << Math.min(failures - 1, 8)));
			return new EmailAttempt(failures, System.currentTimeMillis() + delayMs);
		});
	}

	private static String emailKey(String email) {
		return "email:" + (email == null ? "" : email.trim().toLowerCase());
	}

	private static String ipKey(String ip) {
		return "ip:" + (ip == null || ip.isBlank() ? "unknown" : ip.trim());
	}

	private static final class EmailAttempt {
		final int failures;
		final long blockedUntilMs;

		EmailAttempt(int failures, long blockedUntilMs) {
			this.failures = failures;
			this.blockedUntilMs = blockedUntilMs;
		}
	}
}
