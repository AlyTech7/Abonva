package com.valo.api.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.valo.api.domain.BillingPeriod;
import com.valo.api.domain.Subscription;
import com.valo.api.domain.SubscriptionStatus;
import com.valo.api.domain.UserAccount;
import com.valo.api.domain.UserPreferences;
import com.valo.api.dto.DashboardDtos.CrisisPlan;
import com.valo.api.repository.SubscriptionRepository;
import com.valo.api.repository.UserAccountRepository;
import com.valo.api.repository.UserPreferencesRepository;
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
class CrisisServiceTest {

	@Autowired CrisisService crisisService;
	@Autowired UserAccountRepository users;
	@Autowired UserPreferencesRepository preferences;
	@Autowired SubscriptionRepository subscriptions;
	@Autowired PasswordEncoder passwordEncoder;

	UserAccount user;

	@BeforeEach
	void setUp() {
		subscriptions.deleteAll();
		preferences.deleteAll();
		users.deleteAll();
		user = new UserAccount();
		user.setEmail("crisis-" + UUID.randomUUID() + "@test.app");
		user.setDisplayName("Crisis");
		user.setPasswordHash(passwordEncoder.encode("x"));
		users.save(user);
		UserPreferences prefs = new UserPreferences();
		prefs.setUser(user);
		prefs.setMonthlyBudget(new BigDecimal("30.00"));
		preferences.save(prefs);
	}

	@Test
	void buildPlanSuggestsCutsWhenOverBudget() {
		addSub("Netflix", "15.99");
		addSub("Gym", "29.90");
		CrisisPlan plan = crisisService.buildPlan(user.getId());
		assertTrue(plan.overflow().compareTo(BigDecimal.ZERO) > 0);
		assertFalse(plan.steps().isEmpty());
		assertTrue(plan.totalSaving().compareTo(BigDecimal.ZERO) > 0);
	}

	@Test
	void buildPlanStillOffersOptionalCutsUnderBudget() {
		preferences.findByUserId(user.getId()).ifPresent(p -> {
			p.setMonthlyBudget(new BigDecimal("200.00"));
			preferences.save(p);
		});
		addSub("Spotify", "10.99");
		CrisisPlan plan = crisisService.buildPlan(user.getId());
		assertTrue(plan.overflow().compareTo(BigDecimal.ZERO) == 0);
		assertFalse(plan.steps().isEmpty());
	}

	private void addSub(String name, String price) {
		Subscription s = new Subscription();
		s.setUser(user);
		s.setName(name);
		s.setPrice(new BigDecimal(price));
		s.setBillingPeriod(BillingPeriod.MONTHLY);
		s.setNextBillingDate(LocalDate.now().plusDays(5));
		s.setStatus(SubscriptionStatus.ACTIVE);
		subscriptions.save(s);
	}
}
