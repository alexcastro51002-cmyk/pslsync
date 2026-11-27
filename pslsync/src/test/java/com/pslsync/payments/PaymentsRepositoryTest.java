package com.pslsync.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class PaymentsRepositoryTest {

	@Autowired
	private PaymentRepository paymentRepository;

	@Autowired
	private PaymentReceiptRepository paymentReceiptRepository;

	@Test
	void storesUuidReferencesAndMaskedCardMetadataWithReceiptSnapshot() {
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		Instant now = Instant.parse("2026-11-26T12:00:00Z");

		Payment payment = paymentRepository.saveAndFlush(new Payment(
			billId,
			serviceAccountId,
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"AUTH-123456",
			PaymentStatus.APPROVED,
			now,
			now
		));

		PaymentReceipt receipt = paymentReceiptRepository.saveAndFlush(new PaymentReceipt(
			payment,
			"REC-20261126-0001",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00"),
			new BigDecimal("689.00"),
			"4242",
			now
		));

		assertThat(paymentRepository.existsByBillIdAndStatus(billId, PaymentStatus.APPROVED)).isTrue();
		assertThat(payment.getCardLast4()).isEqualTo("4242");
		assertThat(payment.getCardBrand()).isEqualTo("VISA");
		assertThat(paymentReceiptRepository.findByReceiptFolio("REC-20261126-0001"))
			.isPresent()
			.get()
			.extracting(PaymentReceipt::getId)
			.isEqualTo(receipt.getId());
		assertThat(paymentReceiptRepository.findByPaymentId(payment.getId())).isPresent();
	}

	@Test
	void enforcesUniqueReceiptFolio() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Payment firstPayment = paymentRepository.saveAndFlush(new Payment(
			UUID.randomUUID(),
			UUID.randomUUID(),
			new BigDecimal("300.00"),
			"1111",
			"MASTERCARD",
			"AUTH-001",
			PaymentStatus.APPROVED,
			now,
			now
		));
		Payment secondPayment = paymentRepository.saveAndFlush(new Payment(
			UUID.randomUUID(),
			UUID.randomUUID(),
			new BigDecimal("400.00"),
			"2222",
			"VISA",
			"AUTH-002",
			PaymentStatus.APPROVED,
			now,
			now
		));

		paymentReceiptRepository.saveAndFlush(new PaymentReceipt(
			firstPayment,
			"REC-DUP-0001",
			"Carlos Ruiz",
			"408120004412",
			"2026-10",
			new BigDecimal("120.00"),
			new BigDecimal("300.00"),
			"1111",
			now
		));

		PaymentReceipt duplicateFolio = new PaymentReceipt(
			secondPayment,
			"REC-DUP-0001",
			"Elena Vega",
			"408120009877",
			"2026-10",
			new BigDecimal("160.00"),
			new BigDecimal("400.00"),
			"2222",
			now
		);

		assertThatThrownBy(() -> paymentReceiptRepository.saveAndFlush(duplicateFolio))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}
