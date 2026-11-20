package com.abonva.api.service;

import com.abonva.api.domain.Space;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.repository.ActivityEventRepository;
import com.abonva.api.repository.AiInteractionRepository;
import com.abonva.api.repository.ChargeRecordRepository;
import com.abonva.api.repository.PaymentMethodRepository;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SpaceMemberRepository;
import com.abonva.api.repository.SpaceRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

	private final UserAccountRepository users;
	private final UserPreferencesRepository preferences;
	private final SubscriptionRepository subscriptions;
	private final PriceHistoryRepository priceHistory;
	private final ChargeRecordRepository charges;
	private final PaymentMethodRepository paymentMethods;
	private final AiInteractionRepository aiInteractions;
	private final ActivityEventRepository activityEvents;
	private final SpaceRepository spaces;
	private final SpaceMemberRepository spaceMembers;
	private final ExportService exportService;

	public AccountService(
			UserAccountRepository users,
			UserPreferencesRepository preferences,
			SubscriptionRepository subscriptions,
			PriceHistoryRepository priceHistory,
			ChargeRecordRepository charges,
			PaymentMethodRepository paymentMethods,
			AiInteractionRepository aiInteractions,
			ActivityEventRepository activityEvents,
			SpaceRepository spaces,
			SpaceMemberRepository spaceMembers,
			ExportService exportService) {
		this.users = users;
		this.preferences = preferences;
		this.subscriptions = subscriptions;
		this.priceHistory = priceHistory;
		this.charges = charges;
		this.paymentMethods = paymentMethods;
		this.aiInteractions = aiInteractions;
		this.activityEvents = activityEvents;
		this.spaces = spaces;
		this.spaceMembers = spaceMembers;
		this.exportService = exportService;
	}

	public byte[] exportAllJson(Long userId) {
		UserAccount user = users.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
		String csv = new String(exportService.exportCsv(userId), StandardCharsets.UTF_8);
		String report = new String(exportService.exportReport(userId), StandardCharsets.UTF_8);
		String json = """
				{
				  "exportedAt": "%s",
				  "user": {"id": %d, "email": "%s", "displayName": "%s"},
				  "subscriptionsCsv": %s,
				  "reportTxt": %s
				}
				""".formatted(
				LocalDate.now(),
				user.getId(),
				escape(user.getEmail()),
				escape(user.getDisplayName()),
				quote(csv),
				quote(report));
		return json.getBytes(StandardCharsets.UTF_8);
	}

	@Transactional
	public void deleteAccount(Long userId) {
		UserAccount user = users.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

		List<Subscription> mine = subscriptions.findByUserIdOrderByNextBillingDateAsc(userId);
		for (Subscription sub : mine) {
			priceHistory.deleteBySubscriptionId(sub.getId());
			charges.deleteBySubscriptionId(sub.getId());
		}

		for (Subscription sub : subscriptions.findAll()) {
			boolean dirty = false;
			if (sub.getPayer() != null && sub.getPayer().getId().equals(userId)) {
				sub.setPayer(null);
				dirty = true;
			}
			if (dirty) {
				subscriptions.save(sub);
			}
		}

		subscriptions.deleteAll(mine);
		paymentMethods.deleteAll(paymentMethods.findByUserIdOrderByIdAsc(userId));
		aiInteractions.deleteByUserId(userId);
		activityEvents.deleteByUserId(userId);
		preferences.findByUserId(userId).ifPresent(preferences::delete);

		spaceMembers.deleteByUserId(userId);

		List<Space> owned = spaces.findAll().stream()
				.filter(s -> s.getOwner().getId().equals(userId))
				.toList();
		for (Space space : owned) {
			spaceMembers.deleteBySpaceId(space.getId());
			for (Subscription sub : subscriptions.findAll()) {
				if (sub.getSpace() != null && sub.getSpace().getId().equals(space.getId())) {
					sub.setSpace(null);
					sub.setPayer(null);
					subscriptions.save(sub);
				}
			}
			spaces.delete(space);
		}

		users.delete(user);
	}

	private static String escape(String s) {
		return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
	}

	private static String quote(String s) {
		return "\"" + escape(s).replace("\n", "\\n").replace("\r", "") + "\"";
	}
}
