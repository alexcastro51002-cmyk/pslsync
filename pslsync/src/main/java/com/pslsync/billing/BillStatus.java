package com.pslsync.billing;

/**
 * Estados del ciclo de vida de una factura de consumo eléctrico ({@link ConsumptionBill}).
 */
public enum BillStatus {
	/**
	 * Factura con adeudo vigente dentro de la fecha límite de pago; elegible para cobro.
	 */
	PENDING,
	/**
	 * Factura liquidada en su totalidad; no admite nuevos pagos.
	 */
	PAID,
	/**
	 * Factura cuya fecha límite de pago ha vencido y mantiene adeudo pendiente; sigue siendo elegible para cobro.
	 */
	OVERDUE
}
