package com.abonva.api.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "abonva.google")
public class GoogleAuthProperties {

	/**
	 * Client IDs de OAuth (Web + Android) separados por coma.
	 * El ID token de Google debe tener aud en esta lista.
	 */
	private String clientIds = "";

	public String getClientIds() {
		return clientIds;
	}

	public void setClientIds(String clientIds) {
		this.clientIds = clientIds;
	}
}
