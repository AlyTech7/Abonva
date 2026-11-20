package com.abonva.api.repository;

import com.abonva.api.domain.UserPreferences;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPreferencesRepository extends JpaRepository<UserPreferences, Long> {
	Optional<UserPreferences> findByUserId(Long userId);
}
