package com.pslsync.billing;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConsumptionBillTest {

	private static ConsumptionBill crearFactura(UUID serviceAccountId, BillStatus status, BigDecimal amountDue) {
		return new ConsumptionBill(
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("1420.00"),
			new BigDecimal("1685.00"),
			new BigDecimal("265.00"),
			new BigDecimal("2.6000"),
			amountDue,
			LocalDate.of(2026, 11, 30),
			status,
			Instant.parse("2026-11-01T10:00:00Z")
		);
	}

	@Test
	void esPagableCuandoEsMismaCuentaPendingYMontoExacto() {
		UUID serviceAccountId = UUID.randomUUID();
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.PENDING, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(serviceAccountId, new BigDecimal("689.00"))).isTrue();
	}

	@Test
	void noEsPagableCuandoEsMismaCuentaPaidYMontoExacto() {
		UUID serviceAccountId = UUID.randomUUID();
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.PAID, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(serviceAccountId, new BigDecimal("689.00"))).isFalse();
	}

	@Test
	void esPagableCuandoEsMismaCuentaOverdueYMontoExacto() {
		UUID serviceAccountId = UUID.randomUUID();
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.OVERDUE, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(serviceAccountId, new BigDecimal("689.00"))).isTrue();
	}

	@Test
	void noEsPagableCuandoEsMismaCuentaPendingYMontoDistinto() {
		UUID serviceAccountId = UUID.randomUUID();
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.PENDING, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(serviceAccountId, new BigDecimal("500.00"))).isFalse();
	}

	@Test
	void noEsPagableCuandoServiceAccountIdEsNull() {
		UUID serviceAccountId = UUID.fromString("11111111-1111-1111-1111-111111111111");
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.PENDING, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(null, new BigDecimal("689.00"))).isFalse();
	}

	@Test
	void noEsPagableCuandoServiceAccountIdEsDistintoAlDeLaFactura() {
		UUID serviceAccountId = UUID.fromString("11111111-1111-1111-1111-111111111111");
		UUID otraCuentaId = UUID.fromString("22222222-2222-2222-2222-222222222222");
		ConsumptionBill factura = crearFactura(serviceAccountId, BillStatus.PENDING, new BigDecimal("689.00"));

		assertThat(factura.esPagableCon(otraCuentaId, new BigDecimal("689.00"))).isFalse();
	}
}
