package com.abonva.api.security;

import com.abonva.api.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AbonvaUserDetailsService implements UserDetailsService {

	private final UserAccountRepository users;

	public AbonvaUserDetailsService(UserAccountRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return users.findByEmailIgnoreCase(username)
				.map(u -> new AbonvaUserPrincipal(u.getId(), u.getEmail(), u.getPasswordHash(), u.getDisplayName()))
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}
}
