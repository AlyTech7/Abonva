package com.abonva.api.config;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.Category;
import com.abonva.api.domain.ChargeRecord;
import com.abonva.api.domain.PaymentMethod;
import com.abonva.api.domain.PriceHistory;
import com.abonva.api.domain.Space;
import com.abonva.api.domain.SpaceRole;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.domain.UserPreferences;
import com.abonva.api.dto.SpaceDtos.MemberRequest;
import com.abonva.api.dto.SpaceDtos.SpaceRequest;
import com.abonva.api.dto.SpaceDtos.SpaceResponse;
import com.abonva.api.repository.CategoryRepository;
import com.abonva.api.repository.ChargeRecordRepository;
import com.abonva.api.repository.PaymentMethodRepository;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SpaceRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import com.abonva.api.service.SpaceService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Solo activo con perfil {@code demo}. Nunca en producción sin ese perfil. */
@Component
@Profile("demo")
@Order(2)
public class DataSeeder implements CommandLineRunner {

	private final UserAccountRepository users;
	private final UserPreferencesRepository preferences;
	private final CategoryRepository categories;
	private final PaymentMethodRepository paymentMethods;
	private final SubscriptionRepository subscriptions;
	private final PriceHistoryRepository priceHistory;
	private final ChargeRecordRepository charges;
	private final SpaceRepository spaces;
	private final PasswordEncoder passwordEncoder;
	private final SpaceService spaceService;

	public DataSeeder(
			UserAccountRepository users,
			UserPreferencesRepository preferences,
			CategoryRepository categories,
			PaymentMethodRepository paymentMethods,
			SubscriptionRepository subscriptions,
			PriceHistoryRepository priceHistory,
			ChargeRecordRepository charges,
			SpaceRepository spaces,
			PasswordEncoder passwordEncoder,
			SpaceService spaceService) {
		this.users = users;
		this.preferences = preferences;
		this.categories = categories;
		this.paymentMethods = paymentMethods;
		this.subscriptions = subscriptions;
		this.priceHistory = priceHistory;
		this.charges = charges;
		this.spaces = spaces;
		this.passwordEncoder = passwordEncoder;
		this.spaceService = spaceService;
	}

	@Override
	@Transactional
	public void run(String... args) {
		UserAccount demo = users.findByEmailIgnoreCase("demo@abonva.app").orElseGet(this::createDemoUser);
		UserAccount mate = users.findByEmailIgnoreCase("piso@abonva.app").orElseGet(this::createMateUser);

		spaceService.ensurePersonalSpace(demo);
		spaceService.ensurePersonalSpace(mate);

		boolean hasHome = spaceService.list(demo.getId()).stream()
				.anyMatch(s -> "HOME".equalsIgnoreCase(s.kind()));
		if (!hasHome) {
			SpaceResponse home = spaceService.create(demo.getId(), new SpaceRequest("Piso Centro", "HOME"));
			spaceService.inviteMember(
					demo.getId(),
					home.id(),
					new MemberRequest("piso@abonva.app", SpaceRole.EDITOR, new BigDecimal("50.00")));
			spaceService.acceptInvite(mate.getId(), home.id());
			assignShared(demo.getId(), home.id(), List.of("Netflix", "Spotify", "Gym FitPro", "Disney+"));
		}
	}

	private void assignShared(Long ownerId, Long spaceId, List<String> names) {
		Space space = spaces.findById(spaceId).orElseThrow();
		UserAccount owner = users.findById(ownerId).orElseThrow();
		subscriptions.findByUserIdOrderByNextBillingDateAsc(ownerId).stream()
				.filter(s -> names.contains(s.getName()))
				.forEach(s -> {
					s.setSpace(space);
					s.setPayer(owner);
					subscriptions.save(s);
				});
	}

	private UserAccount createDemoUser() {
		UserAccount demo = new UserAccount();
		demo.setEmail("demo@abonva.app");
		demo.setDisplayName("Salamu Demo");
		demo.setPasswordHash(passwordEncoder.encode("abonva1234"));
		users.save(demo);

		UserPreferences prefs = new UserPreferences();
		prefs.setUser(demo);
		prefs.setMonthlyBudget(new BigDecimal("180.00"));
		prefs.setSavingsGoal(new BigDecimal("45.00"));
		prefs.setAlertDaysBefore(3);
		preferences.save(prefs);

		PaymentMethod visa = pm(demo, "Visa principal", "VISA", "4242");
		PaymentMethod paypal = pm(demo, "PayPal", "PAYPAL", null);
		paymentMethods.saveAll(List.of(visa, paypal));

		Category streaming = categories.findByNameIgnoreCase("Streaming").orElseThrow();
		Category musica = categories.findByNameIgnoreCase("Música").orElseThrow();
		Category cloud = categories.findByNameIgnoreCase("Cloud").orElseThrow();
		Category salud = categories.findByNameIgnoreCase("Salud").orElseThrow();
		Category productividad = categories.findByNameIgnoreCase("Productividad").orElseThrow();
		Category hogar = categories.findByNameIgnoreCase("Hogar").orElseThrow();

		LocalDate today = LocalDate.now();
		create(demo, "Netflix", "15.99", BillingPeriod.MONTHLY, today.plusDays(1), streaming, visa, SubscriptionStatus.ACTIVE);
		create(demo, "Spotify", "10.99", BillingPeriod.MONTHLY, today.plusDays(2), musica, visa, SubscriptionStatus.ACTIVE);
		create(demo, "Disney+", "8.99", BillingPeriod.MONTHLY, today.plusDays(5), streaming, visa, SubscriptionStatus.ACTIVE);
		create(demo, "iCloud 200GB", "2.99", BillingPeriod.MONTHLY, today.plusDays(8), cloud, paypal, SubscriptionStatus.ACTIVE);
		create(demo, "Gym FitPro", "29.90", BillingPeriod.MONTHLY, today.plusDays(3), salud, visa, SubscriptionStatus.ACTIVE);
		create(demo, "ChatGPT Plus", "20.00", BillingPeriod.MONTHLY, today.plusDays(6), productividad, visa, SubscriptionStatus.ACTIVE);
		create(demo, "Adobe CC", "59.99", BillingPeriod.MONTHLY, today.plusDays(12), productividad, visa, SubscriptionStatus.ACTIVE);
		create(demo, "Amazon Prime", "49.90", BillingPeriod.YEARLY, today.plusDays(20), hogar, paypal, SubscriptionStatus.ACTIVE);
		create(demo, "YouTube Premium", "11.99", BillingPeriod.MONTHLY, today.plusDays(4), streaming, visa, SubscriptionStatus.TRIAL);
		create(demo, "Notion AI", "10.00", BillingPeriod.MONTHLY, today.plusDays(15), productividad, paypal, SubscriptionStatus.ACTIVE);
		return demo;
	}

	private UserAccount createMateUser() {
		UserAccount mate = new UserAccount();
		mate.setEmail("piso@abonva.app");
		mate.setDisplayName("Companion Piso");
		mate.setPasswordHash(passwordEncoder.encode("abonva1234"));
		users.save(mate);
		UserPreferences prefs = new UserPreferences();
		prefs.setUser(mate);
		prefs.setMonthlyBudget(new BigDecimal("120.00"));
		prefs.setSavingsGoal(new BigDecimal("30.00"));
		preferences.save(prefs);
		return mate;
	}

	private PaymentMethod pm(UserAccount user, String label, String brand, String lastFour) {
		PaymentMethod method = new PaymentMethod();
		method.setUser(user);
		method.setLabel(label);
		method.setBrand(brand);
		method.setLastFour(lastFour);
		return method;
	}

	private void create(
			UserAccount user,
			String name,
			String price,
			BillingPeriod period,
			LocalDate next,
			Category category,
			PaymentMethod method,
			SubscriptionStatus status) {
		Subscription sub = new Subscription();
		sub.setUser(user);
		sub.setName(name);
		sub.setPrice(new BigDecimal(price));
		sub.setBillingPeriod(period);
		sub.setNextBillingDate(next);
		sub.setCategory(category);
		sub.setPaymentMethod(method);
		sub.setStatus(status);
		subscriptions.save(sub);

		PriceHistory history = new PriceHistory();
		history.setSubscription(sub);
		history.setPrice(sub.getPrice());
		priceHistory.save(history);

		ChargeRecord charge = new ChargeRecord();
		charge.setSubscription(sub);
		charge.setChargeDate(next);
		charge.setAmount(sub.getPrice());
		charge.setStatus("PENDING");
		charges.save(charge);
	}
}
