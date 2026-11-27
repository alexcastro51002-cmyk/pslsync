package com.pslsync.payments;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, UUID> {

	Optional<PaymentReceipt> findByReceiptFolio(String receiptFolio);

	Optional<PaymentReceipt> findByPaymentId(UUID paymentId);
}
