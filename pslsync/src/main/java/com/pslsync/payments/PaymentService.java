package com.pslsync.payments;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final PaymentReceiptRepository paymentReceiptRepository;
	private final PaymentGateway paymentGateway;

	public PaymentService(
		PaymentRepository paymentRepository,
		PaymentReceiptRepository paymentReceiptRepository,
		PaymentGateway paymentGateway
	) {
		this.paymentRepository = paymentRepository;
		this.paymentReceiptRepository = paymentReceiptRepository;
		this.paymentGateway = paymentGateway;
	}

	@Transactional
	public PaymentReceipt procesarPago(
		UUID billId,
		UUID serviceAccountId,
		BigDecimal amountPaid,
		String cardLast4,
		String cardBrand,
		String customerName,
		String serviceNumber,
		String billingPeriod,
		BigDecimal consumedKwh
	) {
		String authorizationCode = paymentGateway.autorizarCargo(billId, cardLast4, cardBrand, amountPaid);
		Instant now = Instant.now();
		Payment savedPayment = paymentRepository.save(new Payment(
			billId,
			serviceAccountId,
			amountPaid,
			cardLast4,
			cardBrand,
			authorizationCode,
			PaymentStatus.APPROVED,
			now,
			now
		));
		String receiptFolio = "REC-" + savedPayment.getId().toString().replace("-", "").toUpperCase(Locale.ROOT);
		return paymentReceiptRepository.save(new PaymentReceipt(
			savedPayment,
			receiptFolio,
			customerName,
			serviceNumber,
			billingPeriod,
			consumedKwh,
			amountPaid,
			cardLast4,
			now
		));
	}
}
