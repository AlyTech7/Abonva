package com.valo.api.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class LoginRateLimiterTest {

	@Test
	void emailUsesProgressiveDelayInsteadOfHardBlock() {
		LoginRateLimiter limiter = new LoginRateLimiter(8, 60, 100, 50, 500);
		for (int i = 0; i < 4; i++) {
			limiter.recordFailure("a@b.com", "1.1.1." + i);
		}
		long start = System.nanoTime();
		assertDoesNotThrow(() -> limiter.check("a@b.com", "9.9.9.9"));
		long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
		assertTrue(elapsedMs >= 50, "expected progressive delay, got " + elapsedMs + "ms");
	}

	@Test
	void blocksByIpAcrossEmails() {
		LoginRateLimiter limiter = new LoginRateLimiter(2, 60, 100, 0, 0);
		limiter.recordFailure("one@test.app", "10.0.0.8");
		limiter.recordFailure("two@test.app", "10.0.0.8");
		assertThrows(ResponseStatusException.class, () -> limiter.check("three@test.app", "10.0.0.8"));
		assertDoesNotThrow(() -> limiter.check("three@test.app", "10.0.0.9"));
	}

	@Test
	void successfulLoginResetsEmailButNotIp() {
		LoginRateLimiter limiter = new LoginRateLimiter(2, 60, 100, 0, 0);
		limiter.recordFailure("a@b.com", "10.0.0.1");
		limiter.resetEmail("a@b.com");
		limiter.recordFailure("b@b.com", "10.0.0.1");
		assertThrows(ResponseStatusException.class, () -> limiter.check("c@b.com", "10.0.0.1"));
	}
}
