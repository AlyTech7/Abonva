package com.valo.api.web;

import com.valo.api.dto.SpaceDtos.MemberRequest;
import com.valo.api.dto.SpaceDtos.SettlementResponse;
import com.valo.api.dto.SpaceDtos.SpaceRequest;
import com.valo.api.dto.SpaceDtos.SpaceResponse;
import com.valo.api.security.ValoUserPrincipal;
import com.valo.api.service.SpaceService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spaces")
public class SpaceController {

	private final SpaceService spaceService;

	public SpaceController(SpaceService spaceService) {
		this.spaceService = spaceService;
	}

	@GetMapping
	public List<SpaceResponse> list(@AuthenticationPrincipal ValoUserPrincipal principal) {
		return spaceService.list(principal.getId());
	}

	@PostMapping
	public SpaceResponse create(
			@AuthenticationPrincipal ValoUserPrincipal principal, @Valid @RequestBody SpaceRequest request) {
		return spaceService.create(principal.getId(), request);
	}

	@PostMapping("/{id}/members")
	public SpaceResponse addMember(
			@AuthenticationPrincipal ValoUserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody MemberRequest request) {
		return spaceService.addMember(principal.getId(), id, request);
	}

	@GetMapping("/{id}/settlement")
	public SettlementResponse settlement(
			@AuthenticationPrincipal ValoUserPrincipal principal, @PathVariable Long id) {
		return spaceService.settle(principal.getId(), id);
	}
}
