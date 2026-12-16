package com.abonva.api.config;

import com.abonva.api.security.GoogleAuthProperties;
import com.abonva.api.security.JwtAuthFilter;
import com.abonva.api.security.JwtProperties;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, GoogleAuthProperties.class})
public class SecurityConfig {

	@Value("${abonva.cors.origins}")
	private String corsOrigins;

	@Value("${abonva.cors.origin-patterns:}")
	private String corsOriginPatterns;

	@Value("${abonva.swagger.public:false}")
	private boolean swaggerPublic;

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
		http.csrf(AbstractHttpConfigurer::disable)
				.cors(Customizer.withDefaults())
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> {
					List<String> publicPaths = new ArrayList<>();
					publicPaths.add("/api/auth/**");
					publicPaths.add("/api/health");
					if (swaggerPublic) {
						publicPaths.add("/v3/api-docs/**");
						publicPaths.add("/swagger-ui/**");
						publicPaths.add("/swagger-ui.html");
					}
					auth.requestMatchers(publicPaths.toArray(String[]::new)).permitAll()
							.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
							.anyRequest().authenticated();
				})
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		List<String> origins = Arrays.stream(corsOrigins.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		List<String> patterns = Arrays.stream(corsOriginPatterns.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		if (!origins.isEmpty()) {
			config.setAllowedOrigins(origins);
		}
		if (!patterns.isEmpty()) {
			config.setAllowedOriginPatterns(patterns);
		}
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}
