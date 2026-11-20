package com.abonva.api.repository;

import com.abonva.api.domain.AiInteraction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiInteractionRepository extends JpaRepository<AiInteraction, Long> {
	java.util.List<AiInteraction> findByUserId(Long userId);

	void deleteByUserId(Long userId);
}
