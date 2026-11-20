package com.valo.api.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class LoginRateLimiterTest {

	@Test
	void blocksAfterMaxAttempts() {
		LoginRateLimiter limiter = new LoginRateLimiter(3, 60);
		assertDoesNotThrow(() -> limiter.check("a@b.com"));
		limiter.recordFailure("a@b.com");
		limiter.recordFailure("a@b.com");
		limiter.recordFailure("a@b.com");
		assertThrows(ResponseStatusException.class, () -> limiter.check("a@b.com"));
		limiter.reset("a@b.com");
		assertDoesNotThrow(() -> limiter.check("a@b.com"));
	}
}
