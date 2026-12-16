package com.abonva.api.service;

import com.abonva.api.domain.MemberStatus;
import com.abonva.api.domain.Space;
import com.abonva.api.domain.SpaceMember;
import com.abonva.api.domain.SpaceRole;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.SpaceDtos.MemberRequest;
import com.abonva.api.dto.SpaceDtos.MemberResponse;
import com.abonva.api.dto.SpaceDtos.PendingInviteResponse;
import com.abonva.api.dto.SpaceDtos.SettlementLine;
import com.abonva.api.dto.SpaceDtos.SettlementResponse;
import com.abonva.api.dto.SpaceDtos.ShareUpdate;
import com.abonva.api.dto.SpaceDtos.SharesRequest;
import com.abonva.api.dto.SpaceDtos.SpaceRequest;
import com.abonva.api.dto.SpaceDtos.SpaceResponse;
import com.abonva.api.repository.SpaceMemberRepository;
import com.abonva.api.repository.SpaceRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SpaceService {

	private static final BigDecimal HUNDRED = new BigDecimal("100.00");
	private static final List<SubscriptionStatus> BILLABLE = List.of(
			SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL);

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
		return spaces.findAllVisibleTo(userId).stream()
				.filter(s -> members.findBySpaceIdAndUserId(s.getId(), userId)
						.map(m -> m.getStatus() == MemberStatus.ACTIVE || m.getStatus() == MemberStatus.PENDING)
						.orElse(false))
				.map(this::toResponse)
				.toList();
	}

	public List<PendingInviteResponse> pendingInvites(Long userId) {
		return members.findByUserIdAndStatus(userId, MemberStatus.PENDING).stream()
				.map(m -> new PendingInviteResponse(
						m.getSpace().getId(),
						m.getSpace().getName(),
						m.getId(),
						m.getUser().getEmail(),
						m.getUser().getDisplayName(),
						m.getStatus()))
				.toList();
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
		ownerMember.setStatus(MemberStatus.ACTIVE);
		ownerMember.setSharePercent(HUNDRED);
		members.save(ownerMember);

		return toResponse(space);
	}

	@Transactional
	public SpaceResponse inviteMember(Long userId, Long spaceId, MemberRequest request) {
		Space space = requireOwner(spaceId, userId);
		if ("PERSONAL".equalsIgnoreCase(space.getKind())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se invitan miembros a un espacio PERSONAL");
		}
		SpaceRole role = request.role() == SpaceRole.OWNER ? SpaceRole.EDITOR : request.role();
		BigDecimal share = role == SpaceRole.VIEWER ? BigDecimal.ZERO.setScale(2) : request.sharePercent();
		if (share.compareTo(HUNDRED) > 0 || share.signum() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Porcentaje inválido");
		}

		// Respuesta genérica: no revelar si el email existe.
		UserAccount invitee = users.findByEmailIgnoreCase(request.email()).orElse(null);
		if (invitee == null || invitee.getId().equals(userId)) {
			return toResponse(space);
		}

		var existing = members.findBySpaceIdAndUserId(spaceId, invitee.getId());
		if (existing.isPresent()) {
			SpaceMember member = existing.get();
			if (member.getStatus() == MemberStatus.ACTIVE || member.getStatus() == MemberStatus.PENDING) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya es miembro o tiene invitación pendiente");
			}
			// Reinvitar tras DECLINED
			member.setStatus(MemberStatus.PENDING);
			member.setRole(role);
			member.setSharePercent(share);
			members.save(member);
			return toResponse(space);
		}

		SpaceMember member = new SpaceMember();
		member.setSpace(space);
		member.setUser(invitee);
		member.setRole(role);
		member.setStatus(MemberStatus.PENDING);
		member.setSharePercent(share);
		members.save(member);
		return toResponse(space);
	}

	/** Compat: antiguo addMember ahora crea invitación PENDING. */
	@Transactional
	public SpaceResponse addMember(Long userId, Long spaceId, MemberRequest request) {
		return inviteMember(userId, spaceId, request);
	}

	@Transactional
	public SpaceResponse acceptInvite(Long userId, Long spaceId) {
		SpaceMember invite = members.findBySpaceIdAndUserId(spaceId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitación no encontrada"));
		if (invite.getStatus() != MemberStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La invitación no está pendiente");
		}
		invite.setStatus(MemberStatus.ACTIVE);
		if (invite.getRole() == SpaceRole.VIEWER) {
			invite.setSharePercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
		}
		members.save(invite);
		rebalanceOwnerShare(spaceId);
		assertSettlingSharesSum100(spaceId);
		return toResponse(invite.getSpace());
	}

	@Transactional
	public void declineInvite(Long userId, Long spaceId) {
		SpaceMember invite = members.findBySpaceIdAndUserId(spaceId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitación no encontrada"));
		if (invite.getStatus() != MemberStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La invitación no está pendiente");
		}
		invite.setStatus(MemberStatus.DECLINED);
		members.save(invite);
	}

	@Transactional
	public SpaceResponse updateShares(Long userId, Long spaceId, SharesRequest request) {
		requireOwner(spaceId, userId);
		Map<Long, SpaceMember> byId = members.findBySpaceIdOrderByIdAsc(spaceId).stream()
				.filter(m -> m.getStatus() == MemberStatus.ACTIVE)
				.collect(Collectors.toMap(SpaceMember::getId, Function.identity()));
		for (ShareUpdate update : request.shares()) {
			SpaceMember member = byId.get(update.memberId());
			if (member == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Miembro activo no encontrado: " + update.memberId());
			}
			if (member.getRole() == SpaceRole.VIEWER) {
				member.setSharePercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
			} else {
				member.setSharePercent(update.sharePercent());
			}
			members.save(member);
		}
		assertSettlingSharesSum100(spaceId);
		return toResponse(spaces.findById(spaceId).orElseThrow());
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
		member.setStatus(MemberStatus.ACTIVE);
		member.setSharePercent(HUNDRED);
		members.save(member);
	}

	public SettlementResponse settle(Long userId, Long spaceId) {
		Space space = spaces.findById(spaceId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio no encontrado"));
		SpaceMember me = members.findBySpaceIdAndUserId(spaceId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No perteneces a este espacio"));
		if (me.getStatus() != MemberStatus.ACTIVE) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Debes aceptar la invitación antes de liquidar");
		}

		assertSettlingSharesSum100(spaceId);

		List<MemberResponse> activeMembers = members.findBySpaceIdOrderByIdAsc(spaceId).stream()
				.filter(m -> m.getStatus() == MemberStatus.ACTIVE)
				.map(this::toMember)
				.toList();
		// VIEWER no participa en liquidación (share 0); solo OWNER/EDITOR.
		List<MemberResponse> settling = activeMembers.stream()
				.filter(m -> m.role() != SpaceRole.VIEWER)
				.toList();

		List<Subscription> spaceSubs = subscriptions.findBySpaceIdAndStatusIn(spaceId, BILLABLE);
		BigDecimal total = spaceSubs.stream()
				.map(this::monthly)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);

		Map<Long, String> names = activeMembers.stream()
				.collect(Collectors.toMap(MemberResponse::userId, MemberResponse::displayName));
		Map<Long, BigDecimal> fairShare = new java.util.HashMap<>();
		Map<Long, BigDecimal> paid = new java.util.HashMap<>();
		for (MemberResponse m : settling) {
			fairShare.put(m.userId(), total.multiply(m.sharePercent())
					.divide(HUNDRED, 2, RoundingMode.HALF_UP));
			paid.put(m.userId(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
		}

		Long ownerId = space.getOwner().getId();
		for (Subscription sub : spaceSubs) {
			Long payerId = sub.getPayer() != null ? sub.getPayer().getId() : ownerId;
			if (!paid.containsKey(payerId)) {
				payerId = ownerId;
			}
			paid.merge(payerId, monthly(sub), BigDecimal::add);
		}

		// Balance = pagó − le corresponde; positivo = le deben, negativo = debe.
		Map<Long, BigDecimal> balance = new java.util.HashMap<>();
		for (Long id : fairShare.keySet()) {
			balance.put(id, paid.getOrDefault(id, BigDecimal.ZERO)
					.subtract(fairShare.get(id))
					.setScale(2, RoundingMode.HALF_UP));
		}

		List<SettlementLine> transfers = new ArrayList<>();
		List<Map.Entry<Long, BigDecimal>> debtors = balance.entrySet().stream()
				.filter(e -> e.getValue().signum() < 0)
				.sorted(Comparator.comparing(e -> e.getValue()))
				.toList();
		List<Map.Entry<Long, BigDecimal>> creditors = balance.entrySet().stream()
				.filter(e -> e.getValue().signum() > 0)
				.sorted(Comparator.comparing((Map.Entry<Long, BigDecimal> e) -> e.getValue()).reversed())
				.toList();

		int i = 0;
		int j = 0;
		java.util.HashMap<Long, BigDecimal> remainingDebt = new java.util.HashMap<>();
		java.util.HashMap<Long, BigDecimal> remainingCredit = new java.util.HashMap<>();
		debtors.forEach(e -> remainingDebt.put(e.getKey(), e.getValue().negate()));
		creditors.forEach(e -> remainingCredit.put(e.getKey(), e.getValue()));
		List<Long> debtorIds = new ArrayList<>(remainingDebt.keySet());
		List<Long> creditorIds = new ArrayList<>(remainingCredit.keySet());
		while (i < debtorIds.size() && j < creditorIds.size()) {
			Long d = debtorIds.get(i);
			Long c = creditorIds.get(j);
			BigDecimal owe = remainingDebt.get(d);
			BigDecimal credit = remainingCredit.get(c);
			BigDecimal amount = owe.min(credit).setScale(2, RoundingMode.HALF_UP);
			if (amount.signum() > 0) {
				transfers.add(new SettlementLine(
						names.get(d),
						names.get(c),
						amount,
						"Compensa según % y quién pagó (payerId)"));
				remainingDebt.put(d, owe.subtract(amount));
				remainingCredit.put(c, credit.subtract(amount));
			}
			if (remainingDebt.get(d).signum() <= 0) {
				i++;
			}
			if (remainingCredit.get(c).signum() <= 0) {
				j++;
			}
		}
		transfers.sort(Comparator.comparing(SettlementLine::amount).reversed());

		String narrative = total.signum() == 0
				? "No hay suscripciones asignadas a este espacio. Asigna cobros compartidos al hogar."
				: transfers.isEmpty()
						? "No hay transferencias: cada uno ya pagó lo que le corresponde."
						: "Liquidación según sharePercent y payerId de cada suscripción del espacio. Total "
								+ total + " EUR.";

		return new SettlementResponse(space.getId(), space.getName(), total, activeMembers, transfers, narrative);
	}

	private void rebalanceOwnerShare(Long spaceId) {
		List<SpaceMember> settling = settlingMembers(spaceId);
		SpaceMember owner = settling.stream()
				.filter(m -> m.getRole() == SpaceRole.OWNER)
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Espacio sin owner"));
		BigDecimal others = settling.stream()
				.filter(m -> !m.getId().equals(owner.getId()))
				.map(SpaceMember::getSharePercent)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		if (others.compareTo(HUNDRED) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"La suma de porcentajes de invitados supera 100%. Ajusta los shares.");
		}
		owner.setSharePercent(HUNDRED.subtract(others).setScale(2, RoundingMode.HALF_UP));
		members.save(owner);
	}

	/** Solo OWNER/EDITOR ACTIVE cuentan para el 100% de liquidación; VIEWER siempre 0%. */
	private void assertSettlingSharesSum100(Long spaceId) {
		BigDecimal sum = settlingMembers(spaceId).stream()
				.map(SpaceMember::getSharePercent)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		if (sum.compareTo(HUNDRED) != 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Los porcentajes de OWNER/EDITOR deben sumar 100 (ahora " + sum + ")");
		}
	}

	private List<SpaceMember> settlingMembers(Long spaceId) {
		return members.findBySpaceIdOrderByIdAsc(spaceId).stream()
				.filter(m -> m.getStatus() == MemberStatus.ACTIVE && m.getRole() != SpaceRole.VIEWER)
				.toList();
	}

	private Space requireOwner(Long spaceId, Long userId) {
		return spaces.findByIdAndOwnerId(spaceId, userId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.FORBIDDEN, "Solo el OWNER puede invitar o cambiar shares"));
	}

	private SpaceResponse toResponse(Space space) {
		List<MemberResponse> memberResponses = members.findBySpaceIdOrderByIdAsc(space.getId()).stream()
				.filter(m -> m.getStatus() != MemberStatus.DECLINED)
				.map(this::toMember)
				.toList();

		BigDecimal sharedMonthly = subscriptions.findBySpaceIdAndStatusIn(space.getId(), BILLABLE).stream()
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
				sharedMonthly);
	}

	private MemberResponse toMember(SpaceMember m) {
		return new MemberResponse(
				m.getId(),
				m.getUser().getId(),
				m.getUser().getEmail(),
				m.getUser().getDisplayName(),
				m.getRole(),
				m.getStatus(),
				m.getSharePercent());
	}

	private BigDecimal monthly(Subscription s) {
		return MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
	}
}
