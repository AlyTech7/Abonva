package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.AlertItem;
import com.abonva.api.repository.SubscriptionRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

	private final SubscriptionRepository subscriptions;
	private final UserPreferencesRepository preferences;

	public AlertService(SubscriptionRepository subscriptions, UserPreferencesRepository preferences) {
		this.subscriptions = subscriptions;
		this.preferences = preferences;
	}

	public List<AlertItem> upcomingAlerts(Long userId) {
		int daysBefore = preferences.findByUserId(userId).map(p -> p.getAlertDaysBefore()).orElse(3);
		LocalDate today = LocalDate.now();
		LocalDate limit = today.plusDays(daysBefore);

		return subscriptions
				.findByUserIdAndStatusIn(
						userId,
						List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL))
				.stream()
				.filter(s -> !s.getNextBillingDate().isAfter(limit))
				.sorted(Comparator.comparing(Subscription::getNextBillingDate))
				.map(s -> {
					int days = (int) ChronoUnit.DAYS.between(today, s.getNextBillingDate());
					String severity = days <= 0 ? "CRITICAL" : days <= 1 ? "HIGH" : "MEDIUM";
					String msg = days <= 0
							? "Cobro hoy: " + s.getName() + " (" + s.getPrice() + " EUR)"
							: "Cobro en " + days + "d: " + s.getName() + " (" + s.getPrice() + " EUR)";
					return new AlertItem(s.getId(), s.getName(), s.getNextBillingDate(), days, severity, msg);
				})
				.toList();
	}
}
