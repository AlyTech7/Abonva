package com.valo.api.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class LoginRateLimiterTest {

	@Test
	void blocksAfterMaxAttemptsByEmail() {
		LoginRateLimiter limiter = new LoginRateLimiter(3, 60, 100);
		assertDoesNotThrow(() -> limiter.check("a@b.com", "1.1.1.1"));
		limiter.recordFailure("a@b.com", "1.1.1.1");
		limiter.recordFailure("a@b.com", "1.1.1.1");
		limiter.recordFailure("a@b.com", "1.1.1.1");
		assertThrows(ResponseStatusException.class, () -> limiter.check("a@b.com", "9.9.9.9"));
		limiter.reset("a@b.com", "1.1.1.1");
		assertDoesNotThrow(() -> limiter.check("a@b.com", "9.9.9.9"));
	}

	@Test
	void blocksByIpAcrossEmails() {
		LoginRateLimiter limiter = new LoginRateLimiter(2, 60, 100);
		limiter.recordFailure("one@test.app", "10.0.0.8");
		limiter.recordFailure("two@test.app", "10.0.0.8");
		assertThrows(ResponseStatusException.class, () -> limiter.check("three@test.app", "10.0.0.8"));
		assertDoesNotThrow(() -> limiter.check("three@test.app", "10.0.0.9"));
	}
}
