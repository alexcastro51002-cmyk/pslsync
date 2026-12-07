package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Contrato de abstracción hacia la pasarela de pagos encargada de autorizar cargos con tarjeta.
 * <p>
 * Por diseño de seguridad, ninguna operación de esta interfaz recibe ni procesa el PAN completo ni el CVV de la
 * tarjeta; solo utiliza los últimos 4 dígitos ({@code cardLast4}) y la marca ({@code cardBrand}).
 */
public interface PaymentGateway {

	/**
	 * Solicita la autorización de un cargo para liquidar la factura indicada.
	 *
	 * @param billId identificador único de la factura a cobrar
	 * @param cardLast4 últimos 4 dígitos de la tarjeta; nunca el PAN completo
	 * @param cardBrand marca comercial de la tarjeta
	 * @param amount importe del cargo a autorizar
	 * @return código de autorización emitido por la pasarela
	 */
	String autorizarCargo(UUID billId, String cardLast4, String cardBrand, BigDecimal amount);
}
