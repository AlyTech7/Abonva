package com.valo.api.config;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class SecretsValidator {

	/** Debe coincidir con el default de application-local.properties (nunca en prod). */
	static final String LOCAL_DEV_JWT_SECRET =
			"ValoLocalDevOnlySecretKeyChangeMeMustBeLongEnough2026!";

	private final String jwtSecret;
	private final String dbPassword;
	private final Environment environment;

	public SecretsValidator(
			@Value("${valo.jwt.secret:}") String jwtSecret,
			@Value("${spring.datasource.password:}") String dbPassword,
			Environment environment) {
		this.jwtSecret = jwtSecret == null ? "" : jwtSecret.trim();
		this.dbPassword = dbPassword == null ? "" : dbPassword;
		this.environment = environment;
	}

	@PostConstruct
	void validate() {
		Set<String> profiles = Arrays.stream(environment.getActiveProfiles())
				.map(String::trim)
				.filter(p -> !p.isEmpty())
				.collect(Collectors.toSet());

		if (profiles.isEmpty()) {
			throw new IllegalStateException(
					"Ningún perfil Spring activo. Define SPRING_PROFILES_ACTIVE (p. ej. local,demo o test).");
		}

		if (jwtSecret.isBlank() || jwtSecret.length() < 32) {
			throw new IllegalStateException(
					"valo.jwt.secret ausente o demasiado corto. Define VALO_JWT_SECRET o el perfil local.");
		}

		boolean local = profiles.contains("local");
		boolean test = profiles.contains("test");

		if (!local && !test && LOCAL_DEV_JWT_SECRET.equals(jwtSecret)) {
			throw new IllegalStateException(
					"valo.jwt.secret es el secreto de desarrollo local. Cámbialo en producción.");
		}

		if (!local && !test && (dbPassword.isBlank() || "valo_secret".equals(dbPassword)
				|| "valo_local_dev_only".equals(dbPassword))) {
			throw new IllegalStateException(
					"spring.datasource.password inseguro o vacío. Define VALO_DB_PASSWORD en producción.");
		}
	}
}
