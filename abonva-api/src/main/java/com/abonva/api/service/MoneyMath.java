package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyMath {
	private MoneyMath() {}

	public static BigDecimal toMonthly(BigDecimal price, BillingPeriod period) {
		return switch (period) {
			case WEEKLY -> price.multiply(new BigDecimal("4.345")).setScale(2, RoundingMode.HALF_UP);
			case MONTHLY -> price.setScale(2, RoundingMode.HALF_UP);
			case QUARTERLY -> price.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);
			case YEARLY -> price.divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
			case CUSTOM -> price.setScale(2, RoundingMode.HALF_UP);
		};
	}
}
