package com.pslsync.billing;

import static org.assertj.core.api.Assertions.assertThat;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class ConsumptionBillServiceTest {

	@Autowired
	private ConsumptionBillRepository consumptionBillRepository;

	@Test
	void consultarConsumoActualPriorizaFacturaPendienteOVencidaMasRecientePorDueDate() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		UUID accountA = UUID.randomUUID();

		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			accountA,
			"2026-08",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 8, 31),
			new BigDecimal("1000.00"),
			new BigDecimal("1200.00"),
			new BigDecimal("200.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("500.00"),
			LocalDate.of(2026, 9, 15),
			BillStatus.OVERDUE,
			now
		));
		ConsumptionBill latestPending = consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			accountA,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("1200.00"),
			new BigDecimal("1465.00"),
			new BigDecimal("265.00"),
			new BigDecimal("2.6000"),
			new BigDecimal("689.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PENDING,
			now
		));
		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			accountA,
			"2026-12",
			LocalDate.of(2026, 11, 1),
			LocalDate.of(2026, 12, 31),
			new BigDecimal("1465.00"),
			new BigDecimal("1600.00"),
			new BigDecimal("135.00"),
			new BigDecimal("2.6000"),
			new BigDecimal("351.00"),
			LocalDate.of(2027, 1, 15),
			BillStatus.PAID,
			now
		));

		UUID accountB = UUID.randomUUID();
		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			accountB,
			"2026-09",
			LocalDate.of(2026, 8, 1),
			LocalDate.of(2026, 9, 30),
			new BigDecimal("300.00"),
			new BigDecimal("400.00"),
			new BigDecimal("100.00"),
			new BigDecimal("2.4000"),
			new BigDecimal("240.00"),
			LocalDate.of(2026, 10, 15),
			BillStatus.PENDING,
			now
		));
		ConsumptionBill latestOverdue = consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			accountB,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("400.00"),
			new BigDecimal("550.00"),
			new BigDecimal("150.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("375.00"),
			LocalDate.of(2026, 11, 20),
			BillStatus.OVERDUE,
			now
		));

		ConsumptionBillService service = new ConsumptionBillService(consumptionBillRepository);

		Optional<ConsumptionBillSummary> resultA = service.consultarConsumoActual(accountA);
		assertThat(resultA).isPresent();
		ConsumptionBillSummary summaryA = resultA.get();
		assertThat(summaryA.billId()).isEqualTo(latestPending.getId());
		assertThat(summaryA.serviceAccountId()).isEqualTo(accountA);
		assertThat(summaryA.billingPeriod()).isEqualTo("2026-10");
		assertThat(summaryA.periodStart()).isEqualTo(LocalDate.of(2026, 9, 1));
		assertThat(summaryA.periodEnd()).isEqualTo(LocalDate.of(2026, 10, 31));
		assertThat(summaryA.previousReadingKwh()).isEqualByComparingTo("1200.00");
		assertThat(summaryA.currentReadingKwh()).isEqualByComparingTo("1465.00");
		assertThat(summaryA.consumedKwh()).isEqualByComparingTo("265.00");
		assertThat(summaryA.tariffRate()).isEqualByComparingTo("2.6000");
		assertThat(summaryA.amountDue()).isEqualByComparingTo("689.00");
		assertThat(summaryA.dueDate()).isEqualTo(LocalDate.of(2026, 11, 30));
		assertThat(summaryA.status()).isEqualTo(BillStatus.PENDING);

		Optional<ConsumptionBillSummary> resultB = service.consultarConsumoActual(accountB);
		assertThat(resultB).isPresent();
		assertThat(resultB.get().billId()).isEqualTo(latestOverdue.getId());
		assertThat(resultB.get().status()).isEqualTo(BillStatus.OVERDUE);
	}

	@Test
	void consultarConsumoActualHaceFallbackALaMasRecientePorPeriodEndCuandoNoHayPendientes() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		UUID serviceAccountId = UUID.randomUUID();

		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			serviceAccountId,
			"2026-08",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 8, 31),
			new BigDecimal("100.00"),
			new BigDecimal("200.00"),
			new BigDecimal("100.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("250.00"),
			LocalDate.of(2026, 9, 15),
			BillStatus.PAID,
			now
		));
		ConsumptionBill latestPaid = consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("200.00"),
			new BigDecimal("350.00"),
			new BigDecimal("150.00"),
			new BigDecimal("2.6000"),
			new BigDecimal("390.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PAID,
			now
		));

		ConsumptionBillService service = new ConsumptionBillService(consumptionBillRepository);

		Optional<ConsumptionBillSummary> result = service.consultarConsumoActual(serviceAccountId);

		assertThat(result).isPresent();
		ConsumptionBillSummary summary = result.get();
		assertThat(summary.billId()).isEqualTo(latestPaid.getId());
		assertThat(summary.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(summary.billingPeriod()).isEqualTo("2026-10");
		assertThat(summary.periodStart()).isEqualTo(LocalDate.of(2026, 9, 1));
		assertThat(summary.periodEnd()).isEqualTo(LocalDate.of(2026, 10, 31));
		assertThat(summary.previousReadingKwh()).isEqualByComparingTo("200.00");
		assertThat(summary.currentReadingKwh()).isEqualByComparingTo("350.00");
		assertThat(summary.consumedKwh()).isEqualByComparingTo("150.00");
		assertThat(summary.tariffRate()).isEqualByComparingTo("2.6000");
		assertThat(summary.amountDue()).isEqualByComparingTo("390.00");
		assertThat(summary.dueDate()).isEqualTo(LocalDate.of(2026, 11, 30));
		assertThat(summary.status()).isEqualTo(BillStatus.PAID);
	}

	@Test
	void consultarConsumoActualRetornaVacioCuandoNoExistenFacturas() {
		ConsumptionBillService service = new ConsumptionBillService(consumptionBillRepository);

		assertThat(service.consultarConsumoActual(UUID.randomUUID())).isEmpty();
	}
}
