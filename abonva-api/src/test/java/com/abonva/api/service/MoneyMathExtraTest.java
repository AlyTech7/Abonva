package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.abonva.api.domain.BillingPeriod;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyMathExtraTest {

	@Test
	void weeklyToMonthly() {
		assertEquals(new BigDecimal("43.45"), MoneyMath.toMonthly(new BigDecimal("10.00"), BillingPeriod.WEEKLY));
	}
}
