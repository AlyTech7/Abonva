package com.abonva.api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.abonva.api.domain.BillingPeriod;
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
import com.abonva.api.security.JwtService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IsolationSecurityTest {

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper mapper;
	@Autowired UserAccountRepository users;
	@Autowired UserPreferencesRepository preferences;
	@Autowired SubscriptionRepository subscriptions;
	@Autowired ChargeRecordRepository charges;
	@Autowired PriceHistoryRepository priceHistory;
	@Autowired SpaceMemberRepository spaceMembers;
	@Autowired SpaceRepository spaces;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired JwtService jwtService;

	String tokenA;
	String tokenB;
	Long subAId;

	@BeforeEach
	void setUp() {
		charges.deleteAll();
		priceHistory.deleteAll();
		subscriptions.deleteAll();
		spaceMembers.deleteAll();
		spaces.deleteAll();
		preferences.deleteAll();
		users.deleteAll();

		String suffix = UUID.randomUUID().toString().substring(0, 8);
		UserAccount a = saveUser("alice-" + suffix + "@test.app", "Alice");
		UserAccount b = saveUser("bob-" + suffix + "@test.app", "Bob");
		tokenA = "Bearer " + jwtService.generateToken(a.getId(), a.getEmail());
		tokenB = "Bearer " + jwtService.generateToken(b.getId(), b.getEmail());

		Subscription sub = new Subscription();
		sub.setUser(a);
		sub.setName("Secret Netflix");
		sub.setPrice(new BigDecimal("15.99"));
		sub.setBillingPeriod(BillingPeriod.MONTHLY);
		sub.setNextBillingDate(LocalDate.now().plusDays(2));
		sub.setStatus(SubscriptionStatus.ACTIVE);
		subAId = subscriptions.save(sub).getId();
	}

	@Test
	void userCannotReadAnotherUsersSubscription() throws Exception {
		mvc.perform(get("/api/subscriptions/" + subAId).header("Authorization", tokenB))
				.andExpect(status().isNotFound());

		mvc.perform(get("/api/subscriptions/" + subAId).header("Authorization", tokenA))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Secret Netflix"));
	}

	@Test
	void userCannotListForeignSubscriptionsViaDashboard() throws Exception {
		mvc.perform(get("/api/subscriptions").header("Authorization", tokenB))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void loginRateLimitBlocksAfterTooManyFailures() throws Exception {
		String email = "nobody-" + UUID.randomUUID() + "@test.app";
		String body = "{\"email\":\"" + email + "\",\"password\":\"wrong\"}";
		for (int i = 0; i < 3; i++) {
			mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
					.andExpect(status().isUnauthorized());
		}
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isTooManyRequests());
	}

	@Test
	void bankCsvPreviewDetectsRecurring() throws Exception {
		String csv = """
				fecha;concepto;importe
				2026-01-05;NETFLIX.COM;-15,99
				2026-02-05;NETFLIX.COM;-15,99
				2026-03-05;NETFLIX.COM;-15,99
				2026-01-10;SUPERMARKET;-42,10
				""";
		String payload = mapper.writeValueAsString(java.util.Map.of("csv", csv));
		MvcResult result = mvc.perform(post("/api/import/bank-csv/preview")
						.header("Authorization", tokenA)
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode arr = mapper.readTree(result.getResponse().getContentAsString());
		org.junit.jupiter.api.Assertions.assertTrue(arr.size() >= 1);
		org.junit.jupiter.api.Assertions.assertTrue(
				arr.get(0).get("merchant").asString().toLowerCase().contains("netflix"));
	}

	private UserAccount saveUser(String email, String name) {
		UserAccount u = new UserAccount();
		u.setEmail(email);
		u.setDisplayName(name);
		u.setPasswordHash(passwordEncoder.encode("pass1234"));
		users.save(u);
		UserPreferences prefs = new UserPreferences();
		prefs.setUser(u);
		prefs.setMonthlyBudget(new BigDecimal("200"));
		preferences.save(prefs);
		return u;
	}
}
