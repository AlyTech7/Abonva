package com.abonva.api.service;

import com.abonva.api.domain.UserPreferences;
import com.abonva.api.dto.SpaceDtos.PreferencesRequest;
import com.abonva.api.dto.SpaceDtos.PreferencesResponse;
import com.abonva.api.repository.UserAccountRepository;
import com.abonva.api.repository.UserPreferencesRepository;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PreferencesService {

	private final UserPreferencesRepository preferences;
	private final UserAccountRepository users;

	public PreferencesService(UserPreferencesRepository preferences, UserAccountRepository users) {
		this.preferences = preferences;
		this.users = users;
	}

	public PreferencesResponse get(Long userId) {
		UserPreferences prefs = preferences.findByUserId(userId).orElseGet(() -> defaultPrefs(userId));
		return toResponse(prefs);
	}

	@Transactional
	public PreferencesResponse update(Long userId, PreferencesRequest request) {
		UserPreferences prefs = preferences.findByUserId(userId).orElseGet(() -> {
			UserPreferences created = new UserPreferences();
			created.setUser(users.findById(userId)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")));
			return created;
		});
		prefs.setCurrency(request.currency().trim().toUpperCase());
		prefs.setAlertDaysBefore(Math.max(0, Math.min(30, request.alertDaysBefore())));
		prefs.setMonthlyBudget(request.monthlyBudget());
		prefs.setSavingsGoal(request.savingsGoal());
		if (request.aiConsent() != null) {
			prefs.setAiConsent(request.aiConsent());
		}
		preferences.save(prefs);
		return toResponse(prefs);
	}

	private UserPreferences defaultPrefs(Long userId) {
		UserPreferences prefs = new UserPreferences();
		prefs.setCurrency("EUR");
		prefs.setAlertDaysBefore(3);
		prefs.setMonthlyBudget(new BigDecimal("200.00"));
		prefs.setSavingsGoal(new BigDecimal("40.00"));
		prefs.setAiConsent(false);
		prefs.setUser(users.findById(userId).orElseThrow());
		return prefs;
	}

	private PreferencesResponse toResponse(UserPreferences prefs) {
		BigDecimal goal = prefs.getSavingsGoal() != null ? prefs.getSavingsGoal() : new BigDecimal("40.00");
		return new PreferencesResponse(
				prefs.getCurrency(),
				prefs.getAlertDaysBefore(),
				prefs.getMonthlyBudget(),
				goal,
				prefs.isAiConsent());
	}
}
