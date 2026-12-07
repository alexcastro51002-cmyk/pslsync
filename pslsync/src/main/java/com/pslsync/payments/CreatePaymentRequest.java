package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Solicitud inmutable para registrar el pago de una factura de consumo eléctrico.
 * <p>
 * Por diseño de seguridad, este DTO únicamente transporta los últimos 4 dígitos ({@code cardLast4}) y la marca de la
 * tarjeta ({@code cardBrand}); nunca recibe ni expone el PAN completo ni el código CVV.
 *
 * @param billId identificador único de la factura a pagar
 * @param serviceAccountId identificador único de la cuenta de servicio asociada
 * @param amountPaid importe a cobrar (debe ser mayor que cero)
 * @param cardLast4 últimos 4 dígitos numéricos de la tarjeta ({@code \d{4}})
 * @param cardBrand marca comercial de la tarjeta (por ejemplo, Visa o Mastercard)
 * @param customerName nombre completo del cliente para la instantánea del comprobante
 * @param serviceNumber número de servicio eléctrico para la instantánea del comprobante
 * @param billingPeriod periodo facturado para la instantánea del comprobante
 * @param consumedKwh energía consumida en kWh para la instantánea del comprobante (mayor o igual que cero)
 */
public record CreatePaymentRequest(
	UUID billId,
	UUID serviceAccountId,
	BigDecimal amountPaid,
	String cardLast4,
	String cardBrand,
	String customerName,
	String serviceNumber,
	String billingPeriod,
	BigDecimal consumedKwh
) {
}
