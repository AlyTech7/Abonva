package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.SpaceDtos.MemberRequest;
import com.abonva.api.dto.SpaceDtos.SpaceRequest;
import com.abonva.api.dto.SpaceDtos.SpaceResponse;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionRequest;
import com.abonva.api.domain.SpaceRole;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
class SpaceRoleAuthorizationTest {

	@Autowired SubscriptionService subscriptionService;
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
	UserAccount viewer;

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
		viewer = user("viewer-" + suffix + "@test.app", "Viewer");
		spaceService.ensurePersonalSpace(owner);
		spaceService.ensurePersonalSpace(viewer);
	}

	@Test
	void viewerCannotAssignSpaceOnUpdate() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(viewer.getEmail(), SpaceRole.VIEWER, BigDecimal.ZERO));
		spaceService.acceptInvite(viewer.getId(), home.id());

		Subscription personal = sub(viewer, "Spotify", "9.99");
		SubscriptionRequest withSpace = requestFor(personal, home.id());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> subscriptionService.update(viewer.getId(), personal.getId(), withSpace));
		assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
		assertTrue(ex.getReason().contains("VIEWER"));
	}

	@Test
	void viewerCannotAssignSpaceOnCreate() {
		SpaceResponse home = spaceService.create(owner.getId(), new SpaceRequest("Piso", "HOME"));
		spaceService.inviteMember(owner.getId(), home.id(),
				new MemberRequest(viewer.getEmail(), SpaceRole.VIEWER, BigDecimal.ZERO));
		spaceService.acceptInvite(viewer.getId(), home.id());

		SubscriptionRequest withSpace = new SubscriptionRequest(
				"Disney+",
				new BigDecimal("8.99"),
				BillingPeriod.MONTHLY,
				LocalDate.now().plusDays(5),
				null,
				null,
				home.id(),
				null,
				SubscriptionStatus.ACTIVE,
				null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> subscriptionService.create(viewer.getId(), withSpace));
		assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
		assertTrue(ex.getReason().contains("VIEWER"));
	}

	private SubscriptionRequest requestFor(Subscription sub, Long spaceId) {
		return new SubscriptionRequest(
				sub.getName(),
				sub.getPrice(),
				sub.getBillingPeriod(),
				sub.getNextBillingDate(),
				sub.getCategory() != null ? sub.getCategory().getId() : null,
				sub.getPaymentMethod() != null ? sub.getPaymentMethod().getId() : null,
				spaceId,
				null,
				sub.getStatus(),
				sub.getNotes());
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