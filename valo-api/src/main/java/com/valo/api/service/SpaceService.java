package com.valo.api.service;

import com.valo.api.domain.Space;
import com.valo.api.domain.SpaceMember;
import com.valo.api.domain.SpaceRole;
import com.valo.api.domain.Subscription;
import com.valo.api.domain.SubscriptionStatus;
import com.valo.api.domain.UserAccount;
import com.valo.api.dto.SpaceDtos.MemberRequest;
import com.valo.api.dto.SpaceDtos.MemberResponse;
import com.valo.api.dto.SpaceDtos.SettlementLine;
import com.valo.api.dto.SpaceDtos.SettlementResponse;
import com.valo.api.dto.SpaceDtos.SpaceRequest;
import com.valo.api.dto.SpaceDtos.SpaceResponse;
import com.valo.api.repository.SpaceMemberRepository;
import com.valo.api.repository.SpaceRepository;
import com.valo.api.repository.SubscriptionRepository;
import com.valo.api.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SpaceService {

	private final SpaceRepository spaces;
	private final SpaceMemberRepository members;
	private final UserAccountRepository users;
	private final SubscriptionRepository subscriptions;

	public SpaceService(
			SpaceRepository spaces,
			SpaceMemberRepository members,
			UserAccountRepository users,
			SubscriptionRepository subscriptions) {
		this.spaces = spaces;
		this.members = members;
		this.users = users;
		this.subscriptions = subscriptions;
	}

	public List<SpaceResponse> list(Long userId) {
		return spaces.findAllVisibleTo(userId).stream().map(this::toResponse).toList();
	}

	@Transactional
	public SpaceResponse create(Long userId, SpaceRequest request) {
		UserAccount owner = users.findById(userId).orElseThrow();
		Space space = new Space();
		space.setName(request.name().trim());
		space.setKind(request.kind().trim().toUpperCase());
		space.setOwner(owner);
		spaces.save(space);

		SpaceMember ownerMember = new SpaceMember();
		ownerMember.setSpace(space);
		ownerMember.setUser(owner);
		ownerMember.setRole(SpaceRole.OWNER);
		ownerMember.setSharePercent(new BigDecimal("100.00"));
		members.save(ownerMember);

		return toResponse(space);
	}

	@Transactional
	public SpaceResponse addMember(Long userId, Long spaceId, MemberRequest request) {
		Space space = requireOwner(spaceId, userId);
		UserAccount invitee = users.findByEmailIgnoreCase(request.email())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no registrado"));
		if (members.existsBySpaceIdAndUserId(spaceId, invitee.getId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya es miembro del espacio");
		}
		SpaceMember member = new SpaceMember();
		member.setSpace(space);
		member.setUser(invitee);
		member.setRole(request.role() == SpaceRole.OWNER ? SpaceRole.EDITOR : request.role());
		member.setSharePercent(request.sharePercent());
		members.save(member);
		return toResponse(space);
	}

	@Transactional
	public void ensurePersonalSpace(UserAccount user) {
		boolean hasPersonal = spaces.findAllVisibleTo(user.getId()).stream()
				.anyMatch(s -> "PERSONAL".equalsIgnoreCase(s.getKind()));
		if (hasPersonal) {
			return;
		}
		Space space = new Space();
		space.setName("Personal");
		space.setKind("PERSONAL");
		space.setOwner(user);
		spaces.save(space);
		SpaceMember member = new SpaceMember();
		member.setSpace(space);
		member.setUser(user);
		member.setRole(SpaceRole.OWNER);
		member.setSharePercent(new BigDecimal("100.00"));
		members.save(member);
	}

	public SettlementResponse settle(Long userId, Long spaceId) {
		Space space = spaces.findById(spaceId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio no encontrado"));
		if (members.findBySpaceIdAndUserId(spaceId, userId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No perteneces a este espacio");
		}

		SpaceResponse detail = toResponse(space);
		BigDecimal total = detail.sharedMonthlyEstimate();
		List<MemberResponse> memberList = detail.members();
		if (memberList.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El espacio no tiene miembros");
		}

		// Owner "adelanta" el total; cada miembro debe su sharePercent.
		List<SettlementLine> transfers = new ArrayList<>();
		String ownerName = space.getOwner().getDisplayName();
		for (MemberResponse m : memberList) {
			if (m.userId().equals(space.getOwner().getId())) {
				continue;
			}
			BigDecimal due = total.multiply(m.sharePercent())
					.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
			if (due.compareTo(BigDecimal.ZERO) > 0) {
				transfers.add(new SettlementLine(
						m.displayName(),
						ownerName,
						due,
						m.sharePercent() + "% de " + total + " EUR"));
			}
		}
		transfers.sort(Comparator.comparing(SettlementLine::amount).reversed());

		String narrative = transfers.isEmpty()
				? "No hay transferencias: solo hay un pagador o el % del resto es 0."
				: "Liquidación del mes: el owner adelanta " + total
						+ " EUR. Los miembros le reembolsan según su %.";

		return new SettlementResponse(space.getId(), space.getName(), total, memberList, transfers, narrative);
	}

	private Space requireOwner(Long spaceId, Long userId) {
		return spaces.findByIdAndOwnerId(spaceId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el owner puede gestionar miembros"));
	}

	private SpaceResponse toResponse(Space space) {
		List<MemberResponse> memberResponses = members.findBySpaceIdOrderByIdAsc(space.getId()).stream()
				.map(m -> new MemberResponse(
						m.getId(),
						m.getUser().getId(),
						m.getUser().getEmail(),
						m.getUser().getDisplayName(),
						m.getRole(),
						m.getSharePercent()))
				.toList();

		BigDecimal ownerMonthly = subscriptions
				.findByUserIdAndStatusIn(
						space.getOwner().getId(),
						List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL))
				.stream()
				.map(this::monthly)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		return new SpaceResponse(
				space.getId(),
				space.getName(),
				space.getKind(),
				space.getOwner().getId(),
				space.getOwner().getDisplayName(),
				memberResponses,
				ownerMonthly);
	}

	private BigDecimal monthly(Subscription s) {
		return MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
	}
}
