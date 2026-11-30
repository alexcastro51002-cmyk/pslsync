package com.pslsync.payments;

import static org.assertj.core.api.Assertions.assertThat;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class PaymentServiceTest {

	@Autowired
	private PaymentRepository paymentRepository;

	@Autowired
	private PaymentReceiptRepository paymentReceiptRepository;

	@Test
	void procesarPagoGuardaPagoGeneraReciboYRegistraCargoEnPasarela() {
		FakePaymentGateway fakeGateway = new FakePaymentGateway();
		PaymentService paymentService = new PaymentService(paymentRepository, paymentReceiptRepository, fakeGateway);

		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		BigDecimal amountPaid = new BigDecimal("689.00");
		BigDecimal consumedKwh = new BigDecimal("265.00");

		PaymentReceipt receipt = paymentService.procesarPago(
			billId,
			serviceAccountId,
			amountPaid,
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			consumedKwh
		);

		List<Payment> payments = paymentRepository.findByBillId(billId);
		assertThat(payments).hasSize(1);
		Payment savedPayment = payments.getFirst();
		assertThat(savedPayment.getId()).isNotNull();
		assertThat(savedPayment.getBillId()).isEqualTo(billId);
		assertThat(savedPayment.getServiceAccountId()).isEqualTo(serviceAccountId);
		assertThat(savedPayment.getAmountPaid()).isEqualByComparingTo(amountPaid);
		assertThat(savedPayment.getCardLast4()).isEqualTo("4242");
		assertThat(savedPayment.getCardBrand()).isEqualTo("VISA");
		assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.APPROVED);
		assertThat(savedPayment.getAuthorizationCode()).isNotBlank();

		assertThat(receipt).isNotNull();
		assertThat(receipt.getId()).isNotNull();
		assertThat(receipt.getReceiptFolio()).isNotBlank();
		assertThat(receipt.getCustomerNameSnapshot()).isEqualTo("Ana López");
		assertThat(receipt.getServiceNumberSnapshot()).isEqualTo("408120001901");
		assertThat(receipt.getBillingPeriodSnapshot()).isEqualTo("2026-10");
		assertThat(receipt.getConsumedKwhSnapshot()).isEqualByComparingTo(consumedKwh);
		assertThat(receipt.getAmountPaid()).isEqualByComparingTo(amountPaid);
		assertThat(receipt.getCardLast4()).isEqualTo("4242");

		assertThat(paymentReceiptRepository.findByPaymentId(savedPayment.getId())).isPresent();

		List<FakePaymentGateway.CargoRegistrado> cargos = fakeGateway.getCargos();
		assertThat(cargos).hasSize(1);
		FakePaymentGateway.CargoRegistrado cargo = cargos.getFirst();
		assertThat(cargo.billId()).isEqualTo(billId);
		assertThat(cargo.cardLast4()).isEqualTo("4242");
		assertThat(cargo.cardBrand()).isEqualTo("VISA");
		assertThat(cargo.amount()).isEqualByComparingTo(amountPaid);
	}
}
