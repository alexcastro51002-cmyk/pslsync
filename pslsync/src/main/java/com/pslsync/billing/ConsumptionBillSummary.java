package com.pslsync.billing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Proyección inmutable del consumo eléctrico y el adeudo de una factura ({@link ConsumptionBill}).
 *
 * @param billId identificador único de la factura
 * @param serviceAccountId identificador único de la cuenta de servicio facturada
 * @param billingPeriod etiqueta del periodo de facturación
 * @param periodStart fecha de inicio del periodo de consumo
 * @param periodEnd fecha de fin del periodo de consumo
 * @param previousReadingKwh lectura anterior del medidor en kWh
 * @param currentReadingKwh lectura actual del medidor en kWh
 * @param consumedKwh energía consumida durante el periodo en kWh
 * @param tariffRate tarifa unitaria aplicada al periodo
 * @param amountDue importe total adeudado
 * @param dueDate fecha límite de pago
 * @param status estado actual de la factura ({@link BillStatus})
 */
public record ConsumptionBillSummary(
	UUID billId,
	UUID serviceAccountId,
	String billingPeriod,
	LocalDate periodStart,
	LocalDate periodEnd,
	BigDecimal previousReadingKwh,
	BigDecimal currentReadingKwh,
	BigDecimal consumedKwh,
	BigDecimal tariffRate,
	BigDecimal amountDue,
	LocalDate dueDate,
	BillStatus status
) {
}
