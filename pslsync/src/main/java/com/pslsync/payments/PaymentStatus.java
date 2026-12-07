package com.pslsync.payments;

/**
 * Estados posibles de una operación de pago ({@link Payment}).
 */
public enum PaymentStatus {
	/**
	 * Pago autorizado por la pasarela y aplicado correctamente; impide pagos duplicados sobre la misma factura.
	 */
	APPROVED,
	/**
	 * Pago rechazado que no liquida la factura asociada.
	 */
	REJECTED
}
