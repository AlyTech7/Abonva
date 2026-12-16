package com.abonva.api.web;

import com.abonva.api.dto.AuthDtos.AuthResponse;
import com.abonva.api.dto.AuthDtos.GoogleLoginRequest;
import com.abonva.api.dto.AuthDtos.LoginRequest;
import com.abonva.api.dto.AuthDtos.RegisterRequest;
import com.abonva.api.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final boolean trustedProxy;

	public AuthController(
			AuthService authService,
			@Value("${abonva.auth.trusted-proxy:false}") boolean trustedProxy) {
		this.authService = authService;
		this.trustedProxy = trustedProxy;
	}

	@PostMapping("/register")
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
		return authService.login(request, clientIp(http));
	}

	@PostMapping("/google")
	public AuthResponse google(@Valid @RequestBody GoogleLoginRequest request, HttpServletRequest http) {
		return authService.loginWithGoogle(request.idToken(), clientIp(http));
	}

	private String clientIp(HttpServletRequest http) {
		if (trustedProxy) {
			String forwarded = http.getHeader("X-Forwarded-For");
			if (forwarded != null && !forwarded.isBlank()) {
				return forwarded.split(",")[0].trim();
			}
			String realIp = http.getHeader("X-Real-IP");
			if (realIp != null && !realIp.isBlank()) {
				return realIp.trim();
			}
		}
		return http.getRemoteAddr() == null ? "unknown" : http.getRemoteAddr();
	}
}
