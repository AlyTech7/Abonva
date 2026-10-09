package com.valo.api.security;

import com.valo.api.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ValoUserDetailsService implements UserDetailsService {

	private final UserAccountRepository users;

	public ValoUserDetailsService(UserAccountRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return users.findByEmailIgnoreCase(username)
				.map(u -> new ValoUserPrincipal(u.getId(), u.getEmail(), u.getPasswordHash(), u.getDisplayName()))
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}
}
