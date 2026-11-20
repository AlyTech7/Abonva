package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.abonva.api.domain.BillingPeriod;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyMathTest {

	@Test
	void monthlyStaysMonthly() {
		assertEquals(new BigDecimal("15.99"), MoneyMath.toMonthly(new BigDecimal("15.99"), BillingPeriod.MONTHLY));
	}

	@Test
	void yearlyDividesByTwelve() {
		assertEquals(new BigDecimal("10.00"), MoneyMath.toMonthly(new BigDecimal("120.00"), BillingPeriod.YEARLY));
	}

	@Test
	void quarterlyDividesByThree() {
		assertEquals(new BigDecimal("20.00"), MoneyMath.toMonthly(new BigDecimal("60.00"), BillingPeriod.QUARTERLY));
	}
}
