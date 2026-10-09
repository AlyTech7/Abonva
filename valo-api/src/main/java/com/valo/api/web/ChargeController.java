package com.valo.api.web;

import com.valo.api.dto.ChargeDtos.ChargeResponse;
import com.valo.api.dto.ChargeDtos.InsightsResponse;
import com.valo.api.dto.ChargeDtos.PriceHistoryResponse;
import com.valo.api.security.ValoUserPrincipal;
import com.valo.api.service.ChargeService;
import com.valo.api.service.InsightsService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChargeController {

	private final ChargeService chargeService;
	private final InsightsService insightsService;

	public ChargeController(ChargeService chargeService, InsightsService insightsService) {
		this.chargeService = chargeService;
		this.insightsService = insightsService;
	}

	@GetMapping("/charges")
	public List<ChargeResponse> charges(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return chargeService.list(principal.getId());
	}

	@PostMapping("/charges/{id}/paid")
	public ChargeResponse markPaid(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return chargeService.markPaid(principal.getId(), id);
	}

	@PostMapping("/charges/{id}/pending")
	public ChargeResponse markPending(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return chargeService.markPending(principal.getId(), id);
	}

	@GetMapping("/subscriptions/{id}/price-history")
	public PriceHistoryResponse priceHistory(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return insightsService.priceHistory(principal.getId(), id);
	}

	@GetMapping("/insights")
	public InsightsResponse insights(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return insightsService.insights(principal.getId());
	}
}
