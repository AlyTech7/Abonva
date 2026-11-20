package com.valo.api.repository;

import com.valo.api.domain.ChargeRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargeRecordRepository extends JpaRepository<ChargeRecord, Long> {
	List<ChargeRecord> findBySubscriptionUserIdOrderByChargeDateAsc(Long userId);

	void deleteBySubscriptionId(Long subscriptionId);
}
