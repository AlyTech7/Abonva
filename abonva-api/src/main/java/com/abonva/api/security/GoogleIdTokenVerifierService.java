package com.abonva.api.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GoogleIdTokenVerifierService {

	private final GoogleAuthProperties properties;

	public GoogleIdTokenVerifierService(GoogleAuthProperties properties) {
		this.properties = properties;
	}

	public record GoogleProfile(String email, String name, boolean emailVerified) {}

	public GoogleProfile verify(String idToken) {
		List<String> audiences = Arrays.stream(properties.getClientIds().split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		if (audiences.isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.SERVICE_UNAVAILABLE,
					"Google Sign-In no configurado (abonva.google.client-ids)");
		}
		GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
						new NetHttpTransport(), GsonFactory.getDefaultInstance())
				.setAudience(audiences)
				.build();
		try {
			GoogleIdToken token = verifier.verify(idToken);
			if (token == null) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token de Google inválido");
			}
			GoogleIdToken.Payload payload = token.getPayload();
			String email = payload.getEmail();
			if (email == null || email.isBlank()) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google no devolvió email");
			}
			boolean verified = Boolean.TRUE.equals(payload.getEmailVerified());
			if (!verified) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email de Google no verificado");
			}
			String name = (String) payload.get("name");
			if (name == null || name.isBlank()) {
				name = email.split("@")[0];
			}
			return new GoogleProfile(email.trim().toLowerCase(), name.trim(), verified);
		} catch (ResponseStatusException e) {
			throw e;
		} catch (GeneralSecurityException | IOException | RuntimeException e) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se pudo verificar Google: " + e.getMessage());
		}
	}
}
