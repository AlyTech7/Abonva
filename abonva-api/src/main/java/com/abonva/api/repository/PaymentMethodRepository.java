package com.abonva.api.repository;

import com.abonva.api.domain.PaymentMethod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
	List<PaymentMethod> findByUserIdOrderByIdAsc(Long userId);
}
