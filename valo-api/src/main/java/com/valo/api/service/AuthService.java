package com.valo.api.service;

import com.valo.api.domain.UserAccount;
import com.valo.api.domain.UserPreferences;
import com.valo.api.dto.AuthDtos.AuthResponse;
import com.valo.api.dto.AuthDtos.LoginRequest;
import com.valo.api.dto.AuthDtos.RegisterRequest;
import com.valo.api.dto.AuthDtos.UserResponse;
import com.valo.api.repository.UserAccountRepository;
import com.valo.api.repository.UserPreferencesRepository;
import com.valo.api.security.JwtService;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private final UserAccountRepository users;
	private final UserPreferencesRepository preferences;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final SpaceService spaceService;
	private final LoginRateLimiter loginRateLimiter;

	public AuthService(
			UserAccountRepository users,
			UserPreferencesRepository preferences,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			SpaceService spaceService,
			LoginRateLimiter loginRateLimiter) {
		this.users = users;
		this.preferences = preferences;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.spaceService = spaceService;
		this.loginRateLimiter = loginRateLimiter;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (users.existsByEmailIgnoreCase(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
		}
		UserAccount user = new UserAccount();
		user.setEmail(request.email().trim().toLowerCase());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setDisplayName(request.displayName().trim());
		users.save(user);

		UserPreferences prefs = new UserPreferences();
		prefs.setUser(user);
		prefs.setCurrency("EUR");
		prefs.setAlertDaysBefore(3);
		prefs.setMonthlyBudget(new BigDecimal("200.00"));
		prefs.setAiConsent(false);
		preferences.save(prefs);
		spaceService.ensurePersonalSpace(user);

		return tokenFor(user);
	}

	public AuthResponse login(LoginRequest request) {
		return login(request, "unknown");
	}

	public AuthResponse login(LoginRequest request, String clientIp) {
		loginRateLimiter.check(request.email(), clientIp);
		UserAccount user = users.findByEmailIgnoreCase(request.email()).orElse(null);
		if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			loginRateLimiter.recordFailure(request.email(), clientIp);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
		}
		loginRateLimiter.resetEmail(request.email());
		return tokenFor(user);
	}

	private AuthResponse tokenFor(UserAccount user) {
		String token = jwtService.generateToken(user.getId(), user.getEmail());
		return new AuthResponse(token, new UserResponse(user.getId(), user.getEmail(), user.getDisplayName()));
	}
}
