package com.abonva.api.repository;

import com.abonva.api.domain.ChargeRecord;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargeRecordRepository extends JpaRepository<ChargeRecord, Long> {
	List<ChargeRecord> findBySubscriptionUserIdOrderByChargeDateAsc(Long userId);

	List<ChargeRecord> findBySubscriptionIdAndStatusAndChargeDate(
			Long subscriptionId, String status, LocalDate chargeDate);

	List<ChargeRecord> findBySubscriptionIdAndStatusOrderByChargeDateAsc(Long subscriptionId, String status);

	void deleteBySubscriptionId(Long subscriptionId);
}
