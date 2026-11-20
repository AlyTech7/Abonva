package com.abonva.api.web;

import com.abonva.api.dto.SpaceDtos.PreferencesRequest;
import com.abonva.api.dto.SpaceDtos.PreferencesResponse;
import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.PreferencesService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/preferences")
public class PreferencesController {

	private final PreferencesService preferencesService;

	public PreferencesController(PreferencesService preferencesService) {
		this.preferencesService = preferencesService;
	}

	@GetMapping
	public PreferencesResponse get(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return preferencesService.get(principal.getId());
	}

	@PutMapping
	public PreferencesResponse update(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @Valid @RequestBody PreferencesRequest request) {
		return preferencesService.update(principal.getId(), request);
	}
}
