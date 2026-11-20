package com.abonva.api.repository;

import com.abonva.api.domain.ChargeRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargeRecordRepository extends JpaRepository<ChargeRecord, Long> {
	List<ChargeRecord> findBySubscriptionUserIdOrderByChargeDateAsc(Long userId);

	void deleteBySubscriptionId(Long subscriptionId);
}
