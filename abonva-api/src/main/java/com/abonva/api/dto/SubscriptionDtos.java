package com.abonva.api.dto;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.SubscriptionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class SubscriptionDtos {
	private SubscriptionDtos() {}

	public record SubscriptionRequest(
			@NotBlank String name,
			@NotNull @DecimalMin("0.0") BigDecimal price,
			@NotNull BillingPeriod billingPeriod,
			@NotNull LocalDate nextBillingDate,
			Long categoryId,
			Long paymentMethodId,
			Long spaceId,
			Long payerId,
			SubscriptionStatus status,
			String notes) {}

	public record SubscriptionResponse(
			Long id,
			String name,
			BigDecimal price,
			BillingPeriod billingPeriod,
			LocalDate nextBillingDate,
			String categoryName,
			String categoryColor,
			Long categoryId,
			Long paymentMethodId,
			String paymentMethodLabel,
			Long spaceId,
			Long payerId,
			SubscriptionStatus status,
			String notes,
			BigDecimal monthlyEquivalent,
			boolean pinned) {}

	public record CategoryResponse(Long id, String name, String color) {}

	public record PaymentMethodResponse(Long id, String label, String brand, String lastFour) {}
}
