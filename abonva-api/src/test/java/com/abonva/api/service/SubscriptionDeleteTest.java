package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.ChargeRecord;
import com.abonva.api.domain.PriceHistory;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.domain.UserPreferences;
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

@SpringBootTest
@ActiveProfiles("test")
class SubscriptionDeleteTest {

	@Autowired SubscriptionService subscriptionService;
	@Autowired UserAccountRepository users;
	@Autowired UserPreferencesRepository preferences;
	@Autowired SubscriptionRepository subscriptions;
	@Autowired ChargeRecordRepository charges;
	@Autowired PriceHistoryRepository priceHistory;
	@Autowired SpaceMemberRepository spaceMembers;
	@Autowired SpaceRepository spaces;
	@Autowired PasswordEncoder passwordEncoder;

	@BeforeEach
	void clean() {
		charges.deleteAll();
		priceHistory.deleteAll();
		subscriptions.deleteAll();
		spaceMembers.deleteAll();
		spaces.deleteAll();
		preferences.deleteAll();
		users.deleteAll();
	}

	@Test
	void deleteRemovesChargesAndPriceHistory() {
		UserAccount user = new UserAccount();
		user.setEmail("del-" + UUID.randomUUID().toString().substring(0, 8) + "@test.app");
		user.setDisplayName("Del");
		user.setPasswordHash(passwordEncoder.encode("secret12"));
		users.save(user);
		UserPreferences prefs = new UserPreferences();
		prefs.setUser(user);
		preferences.save(prefs);

		Subscription sub = new Subscription();
		sub.setUser(user);
		sub.setName("ToDelete");
		sub.setPrice(new BigDecimal("9.99"));
		sub.setBillingPeriod(BillingPeriod.MONTHLY);
		sub.setNextBillingDate(LocalDate.now().plusDays(5));
		sub.setStatus(SubscriptionStatus.ACTIVE);
		subscriptions.save(sub);

		PriceHistory ph = new PriceHistory();
		ph.setSubscription(sub);
		ph.setPrice(sub.getPrice());
		priceHistory.save(ph);

		ChargeRecord charge = new ChargeRecord();
		charge.setSubscription(sub);
		charge.setChargeDate(LocalDate.now());
		charge.setAmount(sub.getPrice());
		charge.setStatus("PENDING");
		charges.save(charge);

		subscriptionService.delete(user.getId(), sub.getId());

		assertTrue(subscriptions.findById(sub.getId()).isEmpty());
		assertEquals(0, priceHistory.count());
		assertEquals(0, charges.count());
	}
}
