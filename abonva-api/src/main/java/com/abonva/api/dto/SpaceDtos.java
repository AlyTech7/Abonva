package com.abonva.api.dto;

import com.abonva.api.domain.MemberStatus;
import com.abonva.api.domain.SpaceRole;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public final class SpaceDtos {
	private SpaceDtos() {}

	public record SpaceRequest(
			@NotBlank String name,
			@NotBlank String kind) {}

	public record MemberRequest(
			@Email @NotBlank String email,
			@NotNull SpaceRole role,
			@NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal sharePercent) {}

	public record MemberResponse(
			Long id,
			Long userId,
			String email,
			String displayName,
			SpaceRole role,
			MemberStatus status,
			BigDecimal sharePercent) {}

	public record PendingInviteResponse(
			Long spaceId,
			String spaceName,
			Long membershipId,
			String email,
			String displayName,
			MemberStatus status) {}

	public record SpaceResponse(
			Long id,
			String name,
			String kind,
			Long ownerId,
			String ownerName,
			List<MemberResponse> members,
			BigDecimal sharedMonthlyEstimate) {}

	public record PreferencesResponse(
			String currency,
			int alertDaysBefore,
			BigDecimal monthlyBudget,
			BigDecimal savingsGoal,
			boolean aiConsent) {}

	public record PreferencesRequest(
			@NotBlank String currency,
			@NotNull Integer alertDaysBefore,
			@NotNull @DecimalMin("0.0") BigDecimal monthlyBudget,
			@NotNull @DecimalMin("0.0") BigDecimal savingsGoal,
			Boolean aiConsent) {}

	public record SettlementLine(
			String fromMember,
			String toMember,
			BigDecimal amount,
			String detail) {}

	public record SettlementResponse(
			Long spaceId,
			String spaceName,
			BigDecimal totalMonthly,
			List<MemberResponse> members,
			List<SettlementLine> transfers,
			String narrative) {}

	public record SharesRequest(
			@NotNull List<ShareUpdate> shares) {}

	public record ShareUpdate(
			@NotNull Long memberId,
			@NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal sharePercent) {}
}
