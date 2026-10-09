package com.valo.api.web;

import com.valo.api.domain.SubscriptionStatus;
import com.valo.api.dto.SubscriptionDtos.CategoryResponse;
import com.valo.api.dto.SubscriptionDtos.PaymentMethodResponse;
import com.valo.api.dto.SubscriptionDtos.SubscriptionRequest;
import com.valo.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.valo.api.security.ValoUserPrincipal;
import com.valo.api.service.SubscriptionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SubscriptionController {

	private final SubscriptionService subscriptionService;

	public SubscriptionController(SubscriptionService subscriptionService) {
		this.subscriptionService = subscriptionService;
	}

	@GetMapping("/subscriptions")
	public List<SubscriptionResponse> list(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return subscriptionService.list(principal.getId());
	}

	@PostMapping("/subscriptions")
	public SubscriptionResponse create(
			@AuthenticationPrincipal ValoUserPrincipal principal, @Valid @RequestBody SubscriptionRequest request) {
		return subscriptionService.create(principal.getId(), request);
	}

	@PutMapping("/subscriptions/{id}")
	public SubscriptionResponse update(
			@AuthenticationPrincipal ValoUserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody SubscriptionRequest request) {
		return subscriptionService.update(principal.getId(), id, request);
	}

	@DeleteMapping("/subscriptions/{id}")
	public void delete(@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		subscriptionService.delete(principal.getId(), id);
	}

	@GetMapping("/subscriptions/{id}")
	public SubscriptionResponse get(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return subscriptionService.get(principal.getId(), id);
	}

	@PostMapping("/subscriptions/{id}/pause")
	public SubscriptionResponse pause(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return subscriptionService.changeStatus(principal.getId(), id, SubscriptionStatus.PAUSED);
	}

	@PostMapping("/subscriptions/{id}/activate")
	public SubscriptionResponse activate(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return subscriptionService.changeStatus(principal.getId(), id, SubscriptionStatus.ACTIVE);
	}

	@PostMapping("/subscriptions/{id}/cancel")
	public SubscriptionResponse cancel(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return subscriptionService.changeStatus(principal.getId(), id, SubscriptionStatus.CANCELLED);
	}

	@PostMapping("/subscriptions/{id}/status")
	public SubscriptionResponse status(
			@AuthenticationPrincipal ValoUserPrincipal principal,
			@PathVariable Long id,
			@RequestBody Map<String, String> body) {
		SubscriptionStatus status = SubscriptionStatus.valueOf(body.getOrDefault("status", "ACTIVE"));
		return subscriptionService.changeStatus(principal.getId(), id, status);
	}

	@PostMapping("/subscriptions/bulk-pause")
	public List<SubscriptionResponse> bulkPause(
			@AuthenticationPrincipal ValoUserPrincipal principal, @RequestBody Map<String, List<Long>> body) {
		return subscriptionService.bulkPause(principal.getId(), body.get("ids"));
	}

	@PostMapping("/subscriptions/{id}/pin")
	public SubscriptionResponse pin(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return subscriptionService.togglePin(principal.getId(), id);
	}

	@GetMapping("/categories")
	public List<CategoryResponse> categories() {
		return subscriptionService.categories();
	}

	@GetMapping("/payment-methods")
	public List<PaymentMethodResponse> paymentMethods(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return subscriptionService.paymentMethods(principal.getId());
	}
}
