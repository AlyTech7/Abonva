package com.abonva.api.repository;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
	List<Subscription> findByUserIdOrderByNextBillingDateAsc(Long userId);
	Optional<Subscription> findByIdAndUserId(Long id, Long userId);
	List<Subscription> findByUserIdAndStatusIn(Long userId, List<SubscriptionStatus> statuses);
	List<Subscription> findBySpaceIdAndStatusIn(Long spaceId, List<SubscriptionStatus> statuses);

	List<Subscription> findBySpaceId(Long spaceId);

	List<Subscription> findByPayerId(Long payerId);
}
