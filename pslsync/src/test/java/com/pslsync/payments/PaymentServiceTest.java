package com.pslsync.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pslsync.talleres.PslsyncApplication;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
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

	@Autowired
	private EntityManager entityManager;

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

	@Test
	void procesarPagoLanzaFacturaYaPagadaExceptionCuandoLaFacturaYaFuePagada() {
		FakePaymentGateway fakeGateway = new FakePaymentGateway();
		PaymentService paymentService = new PaymentService(paymentRepository, paymentReceiptRepository, fakeGateway);

		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		BigDecimal amountPaid = new BigDecimal("689.00");
		BigDecimal consumedKwh = new BigDecimal("265.00");

		paymentService.procesarPago(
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

		assertThatThrownBy(() -> paymentService.procesarPago(
			billId,
			serviceAccountId,
			amountPaid,
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			consumedKwh
		)).isInstanceOf(FacturaYaPagadaException.class);

		assertThat(paymentRepository.findByBillId(billId)).hasSize(1);
		assertThat(fakeGateway.getCargos()).hasSize(1);
	}

	@Test
	void registrarPagoDelegaYRetornaPaymentReceiptView() {
		FakePaymentGateway fakeGateway = new FakePaymentGateway();
		PaymentService paymentService = new PaymentService(paymentRepository, paymentReceiptRepository, fakeGateway);

		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		CreatePaymentRequest request = new CreatePaymentRequest(
			billId,
			serviceAccountId,
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);

		PaymentReceiptView view = paymentService.registrarPago(request);

		List<Payment> payments = paymentRepository.findByBillId(billId);
		assertThat(payments).hasSize(1);
		Payment savedPayment = payments.getFirst();

		assertThat(view.receiptId()).isNotNull();
		assertThat(view.paymentId()).isEqualTo(savedPayment.getId());
		assertThat(view.billId()).isEqualTo(billId);
		assertThat(view.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(view.receiptFolio()).isNotBlank();
		assertThat(view.customerName()).isEqualTo("Ana López");
		assertThat(view.serviceNumber()).isEqualTo("408120001901");
		assertThat(view.billingPeriod()).isEqualTo("2026-10");
		assertThat(view.consumedKwh()).isEqualByComparingTo("265.00");
		assertThat(view.amountPaid()).isEqualByComparingTo("689.00");
		assertThat(view.cardLast4()).isEqualTo("4242");
		assertThat(view.cardBrand()).isEqualTo("VISA");
		assertThat(view.authorizationCode()).isEqualTo(savedPayment.getAuthorizationCode());
		assertThat(view.issuedAt()).isNotNull();

		assertThat(fakeGateway.getCargos()).hasSize(1);
	}

	@Test
	void registrarPagoLanzaFacturaYaPagadaExceptionCuandoFacturaYaFuePagada() {
		FakePaymentGateway fakeGateway = new FakePaymentGateway();
		PaymentService paymentService = new PaymentService(paymentRepository, paymentReceiptRepository, fakeGateway);

		UUID billId = UUID.randomUUID();
		CreatePaymentRequest request = new CreatePaymentRequest(
			billId,
			UUID.randomUUID(),
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);

		paymentService.registrarPago(request);

		assertThatThrownBy(() -> paymentService.registrarPago(request))
			.isInstanceOf(FacturaYaPagadaException.class);

		assertThat(paymentRepository.findByBillId(billId)).hasSize(1);
		assertThat(fakeGateway.getCargos()).hasSize(1);
	}

	@Test
	void consultarReciboPorFolioRetornaVistaCuandoExisteYVacioCuandoNoExiste() {
		FakePaymentGateway fakeGateway = new FakePaymentGateway();
		PaymentService paymentService = new PaymentService(paymentRepository, paymentReceiptRepository, fakeGateway);

		CreatePaymentRequest request = new CreatePaymentRequest(
			UUID.randomUUID(),
			UUID.randomUUID(),
			new BigDecimal("540.50"),
			"1111",
			"MASTERCARD",
			"Carlos Ruiz",
			"408120004412",
			"2026-11",
			new BigDecimal("210.00")
		);

		PaymentReceiptView created = paymentService.registrarPago(request);
		paymentReceiptRepository.flush();
		entityManager.clear();

		Optional<PaymentReceiptView> found = paymentService.consultarReciboPorFolio(created.receiptFolio());

		assertThat(found).isPresent();
		PaymentReceiptView view = found.get();
		assertThat(view.receiptId()).isEqualTo(created.receiptId());
		assertThat(view.paymentId()).isEqualTo(created.paymentId());
		assertThat(view.billId()).isEqualTo(created.billId());
		assertThat(view.serviceAccountId()).isEqualTo(created.serviceAccountId());
		assertThat(view.receiptFolio()).isEqualTo(created.receiptFolio());
		assertThat(view.customerName()).isEqualTo(created.customerName());
		assertThat(view.serviceNumber()).isEqualTo(created.serviceNumber());
		assertThat(view.billingPeriod()).isEqualTo(created.billingPeriod());
		assertThat(view.consumedKwh()).isEqualByComparingTo(created.consumedKwh());
		assertThat(view.amountPaid()).isEqualByComparingTo(created.amountPaid());
		assertThat(view.cardLast4()).isEqualTo(created.cardLast4());
		assertThat(view.cardBrand()).isEqualTo(created.cardBrand());
		assertThat(view.authorizationCode()).isEqualTo(created.authorizationCode());
		assertThat(view.issuedAt()).isEqualTo(created.issuedAt().truncatedTo(ChronoUnit.MICROS));

		assertThat(paymentService.consultarReciboPorFolio("REC-NO-EXISTE")).isEmpty();
	}
}
