package com.valo.api.service;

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

	private final int maxAttempts;
	private final Cache<String, AtomicInteger> attempts;

	public LoginRateLimiter(
			@Value("${valo.auth.login.max-attempts:8}") int maxAttempts,
			@Value("${valo.auth.login.window-seconds:300}") long windowSeconds,
			@Value("${valo.auth.login.cache-max-size:10000}") long cacheMaxSize) {
		this.maxAttempts = maxAttempts;
		this.attempts = Caffeine.newBuilder()
				.maximumSize(cacheMaxSize)
				.expireAfterWrite(Duration.ofSeconds(Math.max(1, windowSeconds)))
				.build();
	}

	public void check(String email, String clientIp) {
		assertUnderLimit(emailKey(email));
		assertUnderLimit(ipKey(clientIp));
	}

	public void recordFailure(String email, String clientIp) {
		bump(emailKey(email));
		bump(ipKey(clientIp));
	}

	public void reset(String email, String clientIp) {
		attempts.invalidate(emailKey(email));
		attempts.invalidate(ipKey(clientIp));
	}

	/** Compat tests: solo email. */
	public void check(String email) {
		check(email, "unknown");
	}

	public void recordFailure(String email) {
		recordFailure(email, "unknown");
	}

	public void reset(String email) {
		reset(email, "unknown");
	}

	private void assertUnderLimit(String key) {
		AtomicInteger count = attempts.getIfPresent(key);
		if (count != null && count.get() >= maxAttempts) {
			throw new ResponseStatusException(
					HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de login. Espera un momento.");
		}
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
