package com.abonva.api.web;

import com.abonva.api.dto.SpaceDtos.MemberRequest;
import com.abonva.api.dto.SpaceDtos.PendingInviteResponse;
import com.abonva.api.dto.SpaceDtos.SettlementResponse;
import com.abonva.api.dto.SpaceDtos.SharesRequest;
import com.abonva.api.dto.SpaceDtos.SpaceRequest;
import com.abonva.api.dto.SpaceDtos.SpaceResponse;
import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.SpaceService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
	public List<SpaceResponse> list(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return spaceService.list(principal.getId());
	}

	@GetMapping("/invites")
	public List<PendingInviteResponse> invites(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return spaceService.pendingInvites(principal.getId());
	}

	@PostMapping
	public SpaceResponse create(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @Valid @RequestBody SpaceRequest request) {
		return spaceService.create(principal.getId(), request);
	}

	@PostMapping("/{id}/members")
	public SpaceResponse inviteMember(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody MemberRequest request) {
		return spaceService.inviteMember(principal.getId(), id, request);
	}

	@PostMapping("/{id}/accept")
	public SpaceResponse accept(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return spaceService.acceptInvite(principal.getId(), id);
	}

	@PostMapping("/{id}/decline")
	public void decline(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		spaceService.declineInvite(principal.getId(), id);
	}

	@PutMapping("/{id}/shares")
	public SpaceResponse updateShares(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody SharesRequest request) {
		return spaceService.updateShares(principal.getId(), id, request);
	}

	@GetMapping("/{id}/settlement")
	public SettlementResponse settlement(
			@AuthenticationPrincipal AbonvaUserPrincipal principal, @PathVariable Long id) {
		return spaceService.settle(principal.getId(), id);
	}
}
