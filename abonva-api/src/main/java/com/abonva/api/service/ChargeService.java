package com.abonva.api.service;

import com.abonva.api.domain.BillingPeriod;
import com.abonva.api.domain.ChargeRecord;
import com.abonva.api.domain.Subscription;
import com.abonva.api.dto.ChargeDtos.ChargeResponse;
import com.abonva.api.repository.ChargeRecordRepository;
import com.abonva.api.repository.SubscriptionRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChargeService {

	private final ChargeRecordRepository charges;
	private final SubscriptionRepository subscriptions;
	private final ActivityService activityService;

	public ChargeService(
			ChargeRecordRepository charges,
			SubscriptionRepository subscriptions,
			ActivityService activityService) {
		this.charges = charges;
		this.subscriptions = subscriptions;
		this.activityService = activityService;
	}

	public List<ChargeResponse> list(Long userId) {
		return charges.findBySubscriptionUserIdOrderByChargeDateAsc(userId).stream()
				.sorted(Comparator.comparing(ChargeRecord::getChargeDate).reversed())
				.map(this::toResponse)
				.toList();
	}

	/** Marca como pagado el próximo cobro PENDING de la suscripción (Radar / decisión rápida). */
	@Transactional
	public ChargeResponse markNextPaidForSubscription(Long userId, Long subscriptionId) {
		Subscription sub = subscriptions.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		List<ChargeRecord> pendingOnDate = charges.findBySubscriptionIdAndStatusAndChargeDate(
				subscriptionId, "PENDING", sub.getNextBillingDate());
		ChargeRecord target = pendingOnDate.stream().findFirst().orElse(null);
		if (target == null) {
			target = charges.findBySubscriptionIdAndStatusOrderByChargeDateAsc(subscriptionId, "PENDING")
					.stream()
					.findFirst()
					.orElse(null);
		}
		if (target == null) {
			target = new ChargeRecord();
			target.setSubscription(sub);
			target.setChargeDate(sub.getNextBillingDate());
			target.setAmount(sub.getPrice());
			target.setStatus("PENDING");
			charges.save(target);
		}
		return markPaid(userId, target.getId());
	}

	@Transactional
	public ChargeResponse markPaid(Long userId, Long chargeId) {
		ChargeRecord charge = charges.findById(chargeId)
				.filter(c -> c.getSubscription().getUser().getId().equals(userId))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cobro no encontrado"));
		if ("PAID".equalsIgnoreCase(charge.getStatus())) {
			return toResponse(charge);
		}
		charge.setStatus("PAID");
		charges.save(charge);

		Subscription sub = charge.getSubscription();
		LocalDate next = advance(sub.getNextBillingDate(), sub.getBillingPeriod());
		sub.setNextBillingDate(next);
		subscriptions.save(sub);

		ChargeRecord upcoming = new ChargeRecord();
		upcoming.setSubscription(sub);
		upcoming.setChargeDate(next);
		upcoming.setAmount(sub.getPrice());
		upcoming.setStatus("PENDING");
		charges.save(upcoming);

		activityService.log(userId, "CHARGE_PAID",
				"Pagado " + sub.getName() + " (" + charge.getAmount() + " EUR). Proximo cobro: " + next);
		return toResponse(charge);
	}

	@Transactional
	public ChargeResponse markPending(Long userId, Long chargeId) {
		ChargeRecord charge = charges.findById(chargeId)
				.filter(c -> c.getSubscription().getUser().getId().equals(userId))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cobro no encontrado"));
		boolean wasPaid = "PAID".equalsIgnoreCase(charge.getStatus());
		charge.setStatus("PENDING");
		charges.save(charge);

		if (wasPaid) {
			Subscription sub = charge.getSubscription();
			LocalDate upcoming = sub.getNextBillingDate();
			for (ChargeRecord future : charges.findBySubscriptionIdAndStatusAndChargeDate(
					sub.getId(), "PENDING", upcoming)) {
				if (!future.getId().equals(charge.getId())) {
					charges.delete(future);
				}
			}
			sub.setNextBillingDate(rewind(upcoming, sub.getBillingPeriod()));
			subscriptions.save(sub);
			activityService.log(userId, "CHARGE_PENDING",
					"Revertido " + sub.getName() + ". Próximo cobro: " + sub.getNextBillingDate());
		}
		return toResponse(charge);
	}

	@Transactional
	public ChargeResponse createNext(Long userId, Long subscriptionId) {
		Subscription sub = subscriptions.findByIdAndUserId(subscriptionId, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		ChargeRecord charge = new ChargeRecord();
		charge.setSubscription(sub);
		charge.setChargeDate(sub.getNextBillingDate());
		charge.setAmount(sub.getPrice());
		charge.setStatus("PENDING");
		charges.save(charge);
		return toResponse(charge);
	}

	private LocalDate advance(LocalDate from, BillingPeriod period) {
		return switch (period) {
			case WEEKLY -> from.plusWeeks(1);
			case MONTHLY -> from.plusMonths(1);
			case QUARTERLY -> from.plusMonths(3);
			case YEARLY -> from.plusYears(1);
			case CUSTOM -> from.plusMonths(1);
		};
	}

	private LocalDate rewind(LocalDate from, BillingPeriod period) {
		return switch (period) {
			case WEEKLY -> from.minusWeeks(1);
			case MONTHLY -> from.minusMonths(1);
			case QUARTERLY -> from.minusMonths(3);
			case YEARLY -> from.minusYears(1);
			case CUSTOM -> from.minusMonths(1);
		};
	}

	private ChargeResponse toResponse(ChargeRecord c) {
		return new ChargeResponse(
				c.getId(),
				c.getSubscription().getId(),
				c.getSubscription().getName(),
				c.getChargeDate(),
				c.getAmount(),
				c.getStatus());
	}
}
