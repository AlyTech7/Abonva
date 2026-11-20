package com.abonva.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(Long userId, String email) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + properties.getExpirationMs());
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("email", email)
				.issuedAt(now)
				.expiration(exp)
				.signWith(key)
				.compact();
	}

	public Long extractUserId(String token) {
		return Long.valueOf(parse(token).getSubject());
	}

	public String extractEmail(String token) {
		return parse(token).get("email", String.class);
	}

	public boolean isValid(String token) {
		try {
			Claims claims = parse(token);
			return claims.getExpiration().after(new Date());
		} catch (Exception ex) {
			return false;
		}
	}

	private Claims parse(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}
}
