package com.abonva.api.repository;

import com.abonva.api.domain.ActivityEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityEventRepository extends JpaRepository<ActivityEvent, Long> {
	List<ActivityEvent> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);

	void deleteByUserId(Long userId);
}
