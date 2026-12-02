package com.abonva.api.web;

import com.abonva.api.dto.ChargeDtos.CancelGuide;
import com.abonva.api.dto.ChargeDtos.ChargeResponse;
import com.abonva.api.dto.ChargeDtos.InsightsResponse;
import com.abonva.api.dto.ChargeDtos.PriceHistoryResponse;
import com.abonva.api.dto.ChargeDtos.PriceRisesResponse;
import com.abonva.api.dto.ChargeDtos.WrappedResponse;
import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.CancelGuideService;
import com.abonva.api.service.ChargeService;
import com.abonva.api.service.InsightsService;
import com.abonva.api.service.PriceAlertService;
import com.abonva.api.service.WrappedService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ChargeController {

	private final ChargeService chargeService;
	private final InsightsService insightsService;
	private final PriceAlertService priceAlertService;
	private final CancelGuideService cancelGuideService;
	private final WrappedService wrappedService;

	public ChargeController(
			ChargeService chargeService,
			InsightsService insightsService,
			PriceAlertService priceAlertService,
			CancelGuideService cancelGuideService,
			WrappedService wrappedService) {
		this.chargeService = chargeService;
		this.insightsService = insightsService;
		this.priceAlertService = priceAlertService;
		this.cancelGuideService = cancelGuideService;
		this.wrappedService = wrappedService;
	}

	@GetMapping("/charges")
	public List<ChargeResponse> charges(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return chargeService.list(principal.getId());
	}

	@PostMapping("/charges/{id}/paid")
	public ChargeResponse markPaid(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return chargeService.markPaid(principal.getId(), id);
	}

	@PostMapping("/subscriptions/{id}/mark-next-paid")
	public ChargeResponse markNextPaid(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return chargeService.markNextPaidForSubscription(principal.getId(), id);
	}

	@PostMapping("/charges/{id}/pending")
	public ChargeResponse markPending(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return chargeService.markPending(principal.getId(), id);
	}

	@GetMapping("/subscriptions/{id}/price-history")
	public PriceHistoryResponse priceHistory(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return insightsService.priceHistory(principal.getId(), id);
	}

	@GetMapping("/insights")
	public InsightsResponse insights(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return insightsService.insights(principal.getId());
	}

	@GetMapping("/insights/price-rises")
	public PriceRisesResponse priceRises(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return priceAlertService.detectRises(principal.getId());
	}

	@GetMapping("/cancel-guides")
	public List<CancelGuide> cancelGuides() {
		return cancelGuideService.all();
	}

	@GetMapping("/cancel-guides/{service}")
	public CancelGuide cancelGuide(@PathVariable String service) {
		return cancelGuideService.findForSubscriptionName(service)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sin guía para " + service));
	}

	@GetMapping("/wrapped")
	public WrappedResponse wrapped(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@RequestParam(required = false) Integer year) {
		return wrappedService.wrapped(principal.getId(), year);
	}
}
