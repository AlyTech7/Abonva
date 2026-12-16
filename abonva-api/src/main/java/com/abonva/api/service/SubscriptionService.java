package com.abonva.api.service;

import com.abonva.api.domain.Category;
import com.abonva.api.domain.MemberStatus;
import com.abonva.api.domain.PaymentMethod;
import com.abonva.api.domain.PriceHistory;
import com.abonva.api.domain.Space;
import com.abonva.api.domain.SpaceMember;
import com.abonva.api.domain.SpaceRole;
import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.dto.SubscriptionDtos.CategoryResponse;
import com.abonva.api.dto.SubscriptionDtos.PaymentMethodResponse;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionRequest;
import com.abonva.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.abonva.api.repository.CategoryRepository;
import com.abonva.api.repository.ChargeRecordRepository;
import com.abonva.api.repository.PaymentMethodRepository;
import com.abonva.api.repository.PriceHistoryRepository;
import com.abonva.api.repository.SpaceMemberRepository;
import com.abonva.api.repository.SpaceRepository;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserAccountRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubscriptionService {

	private final SubscriptionRepository subscriptions;
	private final CategoryRepository categories;
	private final PaymentMethodRepository paymentMethods;
	private final PriceHistoryRepository priceHistory;
	private final ChargeRecordRepository charges;
	private final UserAccountRepository users;
	private final SpaceRepository spaces;
	private final SpaceMemberRepository spaceMembers;
	private final ActivityService activityService;

	public SubscriptionService(
			SubscriptionRepository subscriptions,
			CategoryRepository categories,
			PaymentMethodRepository paymentMethods,
			PriceHistoryRepository priceHistory,
			ChargeRecordRepository charges,
			UserAccountRepository users,
			SpaceRepository spaces,
			SpaceMemberRepository spaceMembers,
			ActivityService activityService) {
		this.subscriptions = subscriptions;
		this.categories = categories;
		this.paymentMethods = paymentMethods;
		this.priceHistory = priceHistory;
		this.charges = charges;
		this.users = users;
		this.spaces = spaces;
		this.spaceMembers = spaceMembers;
		this.activityService = activityService;
	}

	public List<SubscriptionResponse> list(Long userId) {
		return subscriptions.findByUserIdOrderByNextBillingDateAsc(userId).stream()
				.sorted((a, b) -> Boolean.compare(b.isPinned(), a.isPinned()))
				.map(this::toResponse)
				.toList();
	}

	@Transactional
	public SubscriptionResponse create(Long userId, SubscriptionRequest request) {
		UserAccount user = users.findById(userId).orElseThrow();
		Subscription sub = new Subscription();
		apply(sub, user, request);
		subscriptions.save(sub);
		savePrice(sub);
		activityService.log(userId, "SUB_CREATE", "Alta: " + sub.getName());
		return toResponse(sub);
	}

	@Transactional
	public SubscriptionResponse update(Long userId, Long id, SubscriptionRequest request) {
		Subscription sub = subscriptions.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		boolean priceChanged = sub.getPrice().compareTo(request.price()) != 0;
		apply(sub, sub.getUser(), request);
		subscriptions.save(sub);
		if (priceChanged) {
			savePrice(sub);
		}
		return toResponse(sub);
	}

	@Transactional
	public void delete(Long userId, Long id) {
		Subscription sub = subscriptions.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		priceHistory.deleteBySubscriptionId(sub.getId());
		charges.deleteBySubscriptionId(sub.getId());
		subscriptions.delete(sub);
		activityService.log(userId, "SUB_DELETE", "Baja: " + sub.getName());
	}

	@Transactional
	public SubscriptionResponse changeStatus(Long userId, Long id, SubscriptionStatus status) {
		Subscription sub = subscriptions.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		if (status == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido");
		}
		sub.setStatus(status);
		subscriptions.save(sub);
		activityService.log(userId, "SUB_STATUS", sub.getName() + " -> " + status);
		return toResponse(sub);
	}

	@Transactional
	public List<SubscriptionResponse> bulkPause(Long userId, List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona al menos una suscripción");
		}
		List<SubscriptionResponse> result = ids.stream()
				.map(id -> changeStatus(userId, id, SubscriptionStatus.PAUSED))
				.toList();
		activityService.log(userId, "BULK_PAUSE", "Pausadas " + result.size() + " suscripciones");
		return result;
	}

	@Transactional
	public SubscriptionResponse togglePin(Long userId, Long id) {
		Subscription sub = subscriptions.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
		sub.setPinned(!sub.isPinned());
		subscriptions.save(sub);
		activityService.log(userId, "SUB_PIN", sub.getName() + (sub.isPinned() ? " fijada" : " desfijada"));
		return toResponse(sub);
	}

	public SubscriptionResponse get(Long userId, Long id) {
		return subscriptions.findByIdAndUserId(id, userId)
				.map(this::toResponse)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suscripción no encontrada"));
	}

	public List<CategoryResponse> categories() {
		return categories.findAll().stream()
				.map(c -> new CategoryResponse(c.getId(), c.getName(), c.getColor()))
				.toList();
	}

	public List<PaymentMethodResponse> paymentMethods(Long userId) {
		return paymentMethods.findByUserIdOrderByIdAsc(userId).stream()
				.map(p -> new PaymentMethodResponse(p.getId(), p.getLabel(), p.getBrand(), p.getLastFour()))
				.toList();
	}

	private void apply(Subscription sub, UserAccount user, SubscriptionRequest request) {
		sub.setUser(user);
		sub.setName(request.name().trim());
		sub.setPrice(request.price());
		sub.setBillingPeriod(request.billingPeriod());
		sub.setNextBillingDate(request.nextBillingDate());
		sub.setStatus(request.status() == null ? SubscriptionStatus.ACTIVE : request.status());
		sub.setNotes(request.notes());
		if (request.categoryId() != null) {
			Category category = categories.findById(request.categoryId())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría inválida"));
			sub.setCategory(category);
		} else {
			sub.setCategory(null);
		}
		if (request.paymentMethodId() != null) {
			PaymentMethod pm = paymentMethods.findById(request.paymentMethodId())
					.filter(p -> p.getUser().getId().equals(user.getId()))
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Método de pago inválido"));
			sub.setPaymentMethod(pm);
		} else {
			sub.setPaymentMethod(null);
		}
		if (request.spaceId() != null) {
			Space space = spaces.findById(request.spaceId())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Espacio inválido"));
			SpaceMember membership = spaceMembers.findBySpaceIdAndUserId(space.getId(), user.getId())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No perteneces a ese espacio"));
			if (membership.getStatus() != MemberStatus.ACTIVE) {
				throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Debes aceptar la invitación al espacio");
			}
			if (membership.getRole() == SpaceRole.VIEWER) {
				throw new ResponseStatusException(HttpStatus.FORBIDDEN,
						"Los VIEWER no pueden asignar suscripciones al espacio (solo OWNER/EDITOR)");
			}
			sub.setSpace(space);
			if (request.payerId() != null) {
				boolean payerOk = spaceMembers.findBySpaceIdAndUserId(space.getId(), request.payerId())
						.map(m -> m.getStatus() == MemberStatus.ACTIVE)
						.orElse(false);
				if (!payerOk) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "payerId debe ser miembro ACTIVE del espacio");
				}
				sub.setPayer(users.findById(request.payerId()).orElseThrow());
			} else if (sub.getPayer() == null) {
				// Pagador por defecto: quien crea/edita la suscripción, no el owner del espacio.
				sub.setPayer(user);
			}
		} else {
			sub.setSpace(null);
			sub.setPayer(null);
		}
	}

	private void savePrice(Subscription sub) {
		PriceHistory history = new PriceHistory();
		history.setSubscription(sub);
		history.setPrice(sub.getPrice());
		priceHistory.save(history);
	}

	private SubscriptionResponse toResponse(Subscription sub) {
		return new SubscriptionResponse(
				sub.getId(),
				sub.getName(),
				sub.getPrice(),
				sub.getBillingPeriod(),
				sub.getNextBillingDate(),
				sub.getCategory() != null ? sub.getCategory().getName() : "Sin categoría",
				sub.getCategory() != null ? sub.getCategory().getColor() : "#8B9BB0",
				sub.getCategory() != null ? sub.getCategory().getId() : null,
				sub.getPaymentMethod() != null ? sub.getPaymentMethod().getId() : null,
				sub.getPaymentMethod() != null ? sub.getPaymentMethod().getLabel() : null,
				sub.getSpace() != null ? sub.getSpace().getId() : null,
				sub.getPayer() != null ? sub.getPayer().getId() : null,
				sub.getStatus(),
				sub.getNotes(),
				MoneyMath.toMonthly(sub.getPrice(), sub.getBillingPeriod()),
				sub.isPinned());
	}
}
