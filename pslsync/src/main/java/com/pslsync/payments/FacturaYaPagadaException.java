package com.pslsync.payments;

import java.util.UUID;

/**
 * Excepción de dominio no verificada que indica que la factura objetivo ya cuenta con un pago aprobado
 * ({@link PaymentStatus#APPROVED}) y no puede cobrarse nuevamente.
 */
public class FacturaYaPagadaException extends RuntimeException {

	/**
	 * Crea la excepción construyendo el mensaje predeterminado a partir del identificador de la factura.
	 *
	 * @param billId identificador único de la factura que ya fue pagada
	 */
	public FacturaYaPagadaException(UUID billId) {
		super("La factura " + billId + " ya fue pagada");
	}

	/**
	 * Crea la excepción con un mensaje descriptivo personalizado.
	 *
	 * @param message mensaje de detalle sobre el conflicto de pago duplicado
	 */
	public FacturaYaPagadaException(String message) {
		super(message);
	}
}
