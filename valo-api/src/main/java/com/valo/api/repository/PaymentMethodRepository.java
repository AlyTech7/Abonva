package com.valo.api.repository;

import com.valo.api.domain.PaymentMethod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
	List<PaymentMethod> findByUserIdOrderByIdAsc(Long userId);
}
