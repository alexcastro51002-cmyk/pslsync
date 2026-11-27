package com.pslsync.payments;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

	boolean existsByBillIdAndStatus(UUID billId, PaymentStatus status);

	List<Payment> findByBillId(UUID billId);

	List<Payment> findByServiceAccountIdOrderByPaidAtDesc(UUID serviceAccountId);
}
