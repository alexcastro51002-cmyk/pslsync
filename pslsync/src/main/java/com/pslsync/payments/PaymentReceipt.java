package com.pslsync.payments;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA mapeada a la tabla {@code payment_receipts} que almacena el comprobante emitido tras aprobarse un
 * {@link Payment}.
 * <p>
 * Mantiene una relación {@code @OneToOne} obligatoria, única y de carga perezosa con {@link Payment}, un folio único
 * ({@code receiptFolio}) e instantáneas (<em>snapshots</em>) inmutables del cliente, número de servicio, periodo y
 * consumo vigentes al emitirse el recibo. Por seguridad, solo conserva {@code cardLast4} y nunca persiste PAN completo
 * ni CVV.
 */
@Entity
@Table(name = "payment_receipts")
public class PaymentReceipt {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "payment_id", nullable = false, unique = true)
	private Payment payment;

	@Column(name = "receipt_folio", nullable = false, unique = true, length = 40)
	private String receiptFolio;

	@Column(name = "customer_name_snapshot", nullable = false, length = 150)
	private String customerNameSnapshot;

	@Column(name = "service_number_snapshot", nullable = false, length = 20)
	private String serviceNumberSnapshot;

	@Column(name = "billing_period_snapshot", nullable = false, length = 20)
	private String billingPeriodSnapshot;

	@Column(name = "consumed_kwh_snapshot", nullable = false, precision = 10, scale = 2)
	private BigDecimal consumedKwhSnapshot;

	@Column(name = "amount_paid", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountPaid;

	@Column(name = "card_last4", nullable = false, length = 4)
	private String cardLast4;

	@Column(name = "issued_at", nullable = false)
	private Instant issuedAt;

	/**
	 * Constructor sin argumentos requerido por JPA para la instanciación de la entidad.
	 */
	protected PaymentReceipt() {
	}

	/**
	 * Crea un comprobante de pago con las instantáneas históricas del titular y del consumo liquidado.
	 *
	 * @param payment pago aprobado asociado de forma única al recibo
	 * @param receiptFolio folio único del comprobante (máximo 40 caracteres)
	 * @param customerNameSnapshot instantánea del nombre completo del cliente al momento del pago (máximo 150 caracteres)
	 * @param serviceNumberSnapshot instantánea del número de servicio al momento del pago (máximo 20 caracteres)
	 * @param billingPeriodSnapshot instantánea del periodo facturado (máximo 20 caracteres)
	 * @param consumedKwhSnapshot instantánea del consumo en kWh liquidado, precisión {@code (10, 2)}
	 * @param amountPaid importe pagado registrado en el comprobante, precisión {@code (12, 2)}
	 * @param cardLast4 últimos 4 dígitos de la tarjeta utilizada; nunca el PAN completo
	 * @param issuedAt instante de emisión del comprobante
	 */
	public PaymentReceipt(
		Payment payment,
		String receiptFolio,
		String customerNameSnapshot,
		String serviceNumberSnapshot,
		String billingPeriodSnapshot,
		BigDecimal consumedKwhSnapshot,
		BigDecimal amountPaid,
		String cardLast4,
		Instant issuedAt
	) {
		this.payment = payment;
		this.receiptFolio = receiptFolio;
		this.customerNameSnapshot = customerNameSnapshot;
		this.serviceNumberSnapshot = serviceNumberSnapshot;
		this.billingPeriodSnapshot = billingPeriodSnapshot;
		this.consumedKwhSnapshot = consumedKwhSnapshot;
		this.amountPaid = amountPaid;
		this.cardLast4 = cardLast4;
		this.issuedAt = issuedAt;
	}

	/**
	 * Obtiene el identificador único generado para el comprobante.
	 *
	 * @return UUID del recibo, o {@code null} si aún no ha sido persistido
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Obtiene la entidad {@link Payment} respaldada por este comprobante.
	 *
	 * @return pago asociado mediante relación {@code OneToOne} perezosa
	 */
	public Payment getPayment() {
		return payment;
	}

	/**
	 * Obtiene el folio único asignado al comprobante de pago.
	 *
	 * @return folio del recibo
	 */
	public String getReceiptFolio() {
		return receiptFolio;
	}

	/**
	 * Obtiene la instantánea del nombre del titular capturada al momento de emitir el recibo.
	 *
	 * @return nombre del cliente en el momento del pago
	 */
	public String getCustomerNameSnapshot() {
		return customerNameSnapshot;
	}

	/**
	 * Obtiene la instantánea del número de servicio capturada al momento de emitir el recibo.
	 *
	 * @return número de servicio en el momento del pago
	 */
	public String getServiceNumberSnapshot() {
		return serviceNumberSnapshot;
	}

	/**
	 * Obtiene la instantánea del periodo de facturación cubierto por el comprobante.
	 *
	 * @return periodo de facturación
	 */
	public String getBillingPeriodSnapshot() {
		return billingPeriodSnapshot;
	}

	/**
	 * Obtiene la instantánea del consumo eléctrico en kWh liquidado en el recibo.
	 *
	 * @return consumo en kWh
	 */
	public BigDecimal getConsumedKwhSnapshot() {
		return consumedKwhSnapshot;
	}

	/**
	 * Obtiene el importe pagado reflejado en el comprobante.
	 *
	 * @return monto pagado
	 */
	public BigDecimal getAmountPaid() {
		return amountPaid;
	}

	/**
	 * Obtiene los últimos 4 dígitos de la tarjeta mostrada en el comprobante.
	 *
	 * @return cadena de 4 dígitos de la tarjeta
	 */
	public String getCardLast4() {
		return cardLast4;
	}

	/**
	 * Obtiene la marca temporal de emisión del comprobante.
	 *
	 * @return instante de emisión en UTC
	 */
	public Instant getIssuedAt() {
		return issuedAt;
	}
}
