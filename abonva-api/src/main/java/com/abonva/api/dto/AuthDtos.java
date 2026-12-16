package com.abonva.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
	private AuthDtos() {}

	public record RegisterRequest(
			@Email @NotBlank String email,
			@NotBlank @Size(min = 6, max = 72) String password,
			@NotBlank @Size(min = 2, max = 80) String displayName) {}

	public record LoginRequest(
			@Email @NotBlank String email,
			@NotBlank String password) {}

	public record GoogleLoginRequest(@NotBlank String idToken) {}

	public record AuthResponse(String token, UserResponse user) {}

	public record UserResponse(Long id, String email, String displayName) {}
}
