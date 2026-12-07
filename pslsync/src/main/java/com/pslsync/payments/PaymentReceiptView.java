package com.pslsync.payments;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Proyección inmutable de un comprobante de pago ({@link PaymentReceipt}) combinado con los metadatos de
 * autorización del {@link Payment} asociado, devuelta por los endpoints de creación y consulta de recibos.
 *
 * @param receiptId identificador único del comprobante emitido
 * @param paymentId identificador único de la transacción de pago
 * @param billId identificador único de la factura pagada
 * @param serviceAccountId identificador único de la cuenta de servicio eléctrico
 * @param receiptFolio folio único asignado al comprobante
 * @param customerName nombre del cliente registrado en la instantánea del recibo
 * @param serviceNumber número de servicio registrado en la instantánea del recibo
 * @param billingPeriod periodo facturado registrado en la instantánea del recibo
 * @param consumedKwh consumo en kWh registrado en la instantánea del recibo
 * @param amountPaid importe pagado
 * @param cardLast4 últimos 4 dígitos de la tarjeta utilizada
 * @param cardBrand marca comercial de la tarjeta utilizada
 * @param authorizationCode código de autorización devuelto por la pasarela de pagos
 * @param issuedAt instante de emisión del comprobante en UTC
 */
public record PaymentReceiptView(
	UUID receiptId,
	UUID paymentId,
	UUID billId,
	UUID serviceAccountId,
	String receiptFolio,
	String customerName,
	String serviceNumber,
	String billingPeriod,
	BigDecimal consumedKwh,
	BigDecimal amountPaid,
	String cardLast4,
	String cardBrand,
	String authorizationCode,
	Instant issuedAt
) {
}
