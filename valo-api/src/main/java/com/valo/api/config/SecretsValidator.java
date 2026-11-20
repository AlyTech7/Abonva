package com.valo.api.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecretsValidator {

	private final String jwtSecret;
	private final String dbPassword;
	private final String activeProfiles;

	public SecretsValidator(
			@Value("${valo.jwt.secret:}") String jwtSecret,
			@Value("${spring.datasource.password:}") String dbPassword,
			@Value("${spring.profiles.active:}") String activeProfiles) {
		this.jwtSecret = jwtSecret == null ? "" : jwtSecret.trim();
		this.dbPassword = dbPassword == null ? "" : dbPassword;
		this.activeProfiles = activeProfiles == null ? "" : activeProfiles;
	}

	@PostConstruct
	void validate() {
		if (jwtSecret.isBlank() || jwtSecret.length() < 32) {
			throw new IllegalStateException(
					"valo.jwt.secret ausente o demasiado corto. Define VALO_JWT_SECRET o activa el perfil local.");
		}
		boolean localOrTest = activeProfiles.contains("local")
				|| activeProfiles.contains("test")
				|| activeProfiles.isBlank(); // spring.profiles.default=local
		if (!localOrTest && (dbPassword.isBlank() || "valo_secret".equals(dbPassword))) {
			throw new IllegalStateException(
					"spring.datasource.password inseguro. Define VALO_DB_PASSWORD en producción.");
		}
	}
}
