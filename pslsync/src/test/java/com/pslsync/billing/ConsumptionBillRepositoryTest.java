package com.pslsync.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class ConsumptionBillRepositoryTest {

	@Autowired
	private ConsumptionBillRepository consumptionBillRepository;

	@Test
	void storesServiceAccountIdAsUuidAndQueriesLatestPendingBill() {
		UUID serviceAccountId = UUID.randomUUID();
		Instant now = Instant.parse("2026-11-26T12:00:00Z");

		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			serviceAccountId,
			"2026-08",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 8, 31),
			new BigDecimal("1200.00"),
			new BigDecimal("1420.00"),
			new BigDecimal("220.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("550.00"),
			LocalDate.of(2026, 9, 15),
			BillStatus.PAID,
			now
		));

		ConsumptionBill pendingBill = consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("1420.00"),
			new BigDecimal("1685.00"),
			new BigDecimal("265.00"),
			new BigDecimal("2.6000"),
			new BigDecimal("689.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PENDING,
			now
		));

		Optional<ConsumptionBill> foundPending = consumptionBillRepository
			.findFirstByServiceAccountIdAndStatusInOrderByDueDateDesc(
				serviceAccountId,
				List.of(BillStatus.PENDING, BillStatus.OVERDUE)
			);

		assertThat(foundPending).isPresent();
		assertThat(foundPending.get().getId()).isEqualTo(pendingBill.getId());
		assertThat(foundPending.get().getServiceAccountId()).isEqualTo(serviceAccountId);
		assertThat(consumptionBillRepository.findByServiceAccountIdAndBillingPeriod(serviceAccountId, "2026-10"))
			.isPresent();
	}

	@Test
	void enforcesUniqueServiceAccountAndBillingPeriod() {
		UUID serviceAccountId = UUID.randomUUID();
		Instant now = Instant.parse("2026-11-26T12:00:00Z");

		consumptionBillRepository.saveAndFlush(new ConsumptionBill(
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("100.00"),
			new BigDecimal("200.00"),
			new BigDecimal("100.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("250.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PENDING,
			now
		));

		ConsumptionBill duplicate = new ConsumptionBill(
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("200.00"),
			new BigDecimal("300.00"),
			new BigDecimal("100.00"),
			new BigDecimal("2.5000"),
			new BigDecimal("250.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PENDING,
			now
		);

		assertThatThrownBy(() -> consumptionBillRepository.saveAndFlush(duplicate))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}
