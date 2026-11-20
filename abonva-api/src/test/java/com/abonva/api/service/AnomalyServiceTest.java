package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.domain.UserPreferences;
import com.abonva.api.dto.DashboardDtos.AnomalyItem;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AnomalyServiceTest {

	@Autowired AnomalyService anomalyService;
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
		user.setEmail("anomaly-" + UUID.randomUUID() + "@test.app");
		user.setDisplayName("Anomaly");
		user.setPasswordHash(passwordEncoder.encode("x"));
		users.save(user);
		UserPreferences prefs = new UserPreferences();
		prefs.setUser(user);
		prefs.setMonthlyBudget(new BigDecimal("50.00"));
		preferences.save(prefs);
	}

	@Test
	void detectsDuplicateNames() {
		add("Netflix", "15.99", SubscriptionStatus.ACTIVE);
		add("netflix", "12.99", SubscriptionStatus.ACTIVE);
		List<AnomalyItem> items = anomalyService.detect(user.getId());
		assertTrue(items.stream().anyMatch(a -> "DUPLICATE".equals(a.type())));
	}

	@Test
	void detectsTrialRisk() {
		add("Disney+", "8.99", SubscriptionStatus.TRIAL);
		List<AnomalyItem> items = anomalyService.detect(user.getId());
		assertTrue(items.stream().anyMatch(a -> "TRIAL_RISK".equals(a.type())));
	}

	@Test
	void detectsBudgetOver() {
		add("Adobe", "59.99", SubscriptionStatus.ACTIVE);
		List<AnomalyItem> items = anomalyService.detect(user.getId());
		assertTrue(items.stream().anyMatch(a -> "BUDGET_OVER".equals(a.type())));
	}

	private void add(String name, String price, SubscriptionStatus status) {
		Subscription s = new Subscription();
		s.setUser(user);
		s.setName(name);
		s.setPrice(new BigDecimal(price));
		s.setBillingPeriod(BillingPeriod.MONTHLY);
		s.setNextBillingDate(LocalDate.now().plusDays(3));
		s.setStatus(status);
		subscriptions.save(s);
	}
}
