package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class LoginRateLimiterTest {

	@Test
	void emailBackoffReturnsWaitMessageWhileBlocked() {
		LoginRateLimiter limiter = new LoginRateLimiter(8, 60, 100, 1500, 5000);
		limiter.recordFailure("a@b.com", "1.1.1.1");
		ResponseStatusException ex = assertThrows(
				ResponseStatusException.class, () -> limiter.check("a@b.com", "9.9.9.9"));
		assertTrue(ex.getReason() != null && ex.getReason().contains("Espera"));
		assertTrue(ex.getReason().contains("segundos"));
	}

	@Test
	void emailBackoffAllowsRetryAfterDelay() throws InterruptedException {
		LoginRateLimiter limiter = new LoginRateLimiter(8, 60, 100, 40, 5000);
		limiter.recordFailure("a@b.com", "1.1.1.1");
		assertThrows(ResponseStatusException.class, () -> limiter.check("a@b.com", "9.9.9.9"));
		Thread.sleep(60);
		assertDoesNotThrow(() -> limiter.check("a@b.com", "9.9.9.9"));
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
