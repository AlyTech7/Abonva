package com.valo.api.repository;

import com.valo.api.domain.PriceHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
	List<PriceHistory> findBySubscriptionIdOrderByRecordedAtAsc(Long subscriptionId);

	void deleteBySubscriptionId(Long subscriptionId);
}
