package com.valo.api.repository;

import com.valo.api.domain.UserPreferences;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPreferencesRepository extends JpaRepository<UserPreferences, Long> {
	Optional<UserPreferences> findByUserId(Long userId);
}
