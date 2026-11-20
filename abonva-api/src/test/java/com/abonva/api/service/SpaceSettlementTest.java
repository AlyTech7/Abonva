package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.MemberStatus;
import com.abonva.api.domain.Space;
import com.abonva.api.domain.SpaceMember;
import com.abonva.api.domain.SpaceRole;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.SpaceDtos.MemberRequest;
import com.abonva.api.dto.SpaceDtos.SettlementResponse;
import com.abonva.api.dto.SpaceDtos.SpaceRequest;
import com.abonva.api.dto.SpaceDtos.SpaceResponse;
import com.abonva.api.repository.ChargeRecordRepository;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SpaceMemberRepository;
import com.abonva.api.repository.SpaceRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
class SpaceSettlementTest {

	@Autowired SpaceService spaceService;
	@Autowired UserAccountRepository users;
	@Autowired UserPreferencesRepository preferences;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired SubscriptionRepository subscriptions;
	@Autowired ChargeRecordRepository charges;
	@Autowired PriceHistoryRepository priceHistory;
	@Autowired SpaceRepository spaces;
	@Autowired SpaceMemberRepository members;

	UserAccount owner;
	UserAccount mate;

	@BeforeEach
	void setUp() {
		charges.deleteAll();
		priceHistory.deleteAll();
		subscriptions.deleteAll();
		members.deleteAll();
		spaces.deleteAll();
		preferences.deleteAll();
		users.deleteAll();

		String suffix = UUID.randomUUID().toString().substring(0, 8);
		owner = user("owner-" + suffix + "@test.app", "Owner");
		mate = user("mate-" + suffix + "@test.app", "Mate");
		spaceService.ensurePersonalSpace(owner);
		spaceService.ensurePersonalSpace(mate);
	}

	@Test
	void settlementUsesOnlySubscriptionsAssignedToSpace() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("40.00")));
		spaceService.acceptInvite(mate.getId(), home.id());

		Subscription shared = sub(owner, "Netflix", "20.00");
		shared.setSpace(spaces.findById(home.id()).orElseThrow());
		subscriptions.save(shared);
		sub(owner, "Personal Gym", "50.00"); // no spaceId → no entra en liquidación

		SettlementResponse settle = spaceService.settle(owner.getId(), home.id());
		assertEquals(new BigDecimal("20.00"), settle.totalMonthly());
		assertEquals(1, settle.transfers().size());
		assertEquals(new BigDecimal("8.00"), settle.transfers().getFirst().amount());
	}

	@Test
	void inviteRequiresAcceptanceBeforeActiveMembership() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("50.00")));

		SpaceMember pending = members.findBySpaceIdAndUserId(home.id(), mate.getId()).orElseThrow();
		assertEquals(MemberStatus.PENDING, pending.getStatus());

		assertThrows(ResponseStatusException.class, () -> spaceService.settle(mate.getId(), home.id()));

		spaceService.acceptInvite(mate.getId(), home.id());
		assertEquals(MemberStatus.ACTIVE,
				members.findBySpaceIdAndUserId(home.id(), mate.getId()).orElseThrow().getStatus());

		BigDecimal sum = members.findBySpaceIdOrderByIdAsc(home.id()).stream()
				.filter(m -> m.getStatus() == MemberStatus.ACTIVE)
				.map(SpaceMember::getSharePercent)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		assertEquals(0, sum.compareTo(new BigDecimal("100.00")));
	}

	@Test
	void settleUsesPayerNotOnlyOwner() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("50.00")));
		spaceService.acceptInvite(mate.getId(), home.id());

		Subscription shared = sub(owner, "Netflix", "20.00");
		shared.setSpace(spaces.findById(home.id()).orElseThrow());
		shared.setPayer(mate);
		subscriptions.save(shared);

		SettlementResponse settle = spaceService.settle(owner.getId(), home.id());
		assertEquals(new BigDecimal("20.00"), settle.totalMonthly());
		assertEquals(1, settle.transfers().size());
		assertEquals("Owner", settle.transfers().getFirst().fromMember());
		assertEquals("Mate", settle.transfers().getFirst().toMember());
		assertEquals(new BigDecimal("10.00"), settle.transfers().getFirst().amount());
	}

	@Test
	void canReinviteAfterDecline() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("50.00")));
		spaceService.declineInvite(mate.getId(), home.id());
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("40.00")));
		assertEquals(MemberStatus.PENDING,
				members.findBySpaceIdAndUserId(home.id(), mate.getId()).orElseThrow().getStatus());
	}

	@Test
	void sharesMustSumTo100() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(mate.getEmail(), SpaceRole.EDITOR, new BigDecimal("60.00")));
		spaceService.acceptInvite(mate.getId(), home.id());

		var ownerMember = members.findBySpaceIdAndUserId(home.id(), owner.getId()).orElseThrow();
		ownerMember.setSharePercent(new BigDecimal("50.00"));
		members.save(ownerMember);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> spaceService.settle(owner.getId(), home.id()));
		assertTrue(ex.getReason().contains("100"));
	}

	private UserAccount user(String email, String name) {
		UserAccount u = new UserAccount();
		u.setEmail(email);
		u.setDisplayName(name);
		u.setPasswordHash(passwordEncoder.encode("secret123"));
		return users.save(u);
	}

	private Subscription sub(UserAccount user, String name, String price) {
		Subscription s = new Subscription();
		s.setUser(user);
		s.setName(name);
		s.setPrice(new BigDecimal(price));
		s.setBillingPeriod(BillingPeriod.MONTHLY);
		s.setNextBillingDate(LocalDate.now().plusDays(3));
		s.setStatus(SubscriptionStatus.ACTIVE);
		return subscriptions.save(s);
	}
}
