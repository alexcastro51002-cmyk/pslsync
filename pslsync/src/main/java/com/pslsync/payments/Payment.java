package com.pslsync.payments;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA mapeada a la tabla {@code payments} (con índices {@code idx_payments_bill_id} y
 * {@code idx_payments_service_account_id}) que registra la transacción de cobro de una factura de consumo eléctrico.
 * <p>
 * Invariantes de seguridad y persistencia:
 * <ul>
 *   <li>Nunca se almacena el número completo de tarjeta (PAN) ni el código de seguridad (CVV); únicamente se
 *       persisten los últimos 4 dígitos ({@code cardLast4}, longitud 4) y la marca ({@code cardBrand}).</li>
 *   <li>{@code createdAt} es inmutable ({@code updatable = false}) y, si llega como {@code null}, el callback
 *       {@code @PrePersist} lo inicializa con {@link Instant#now()}.</li>
 * </ul>
 */
@Entity
@Table(
	name = "payments",
	indexes = {
		@Index(name = "idx_payments_bill_id", columnList = "bill_id"),
		@Index(name = "idx_payments_service_account_id", columnList = "service_account_id")
	}
)
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "bill_id", nullable = false)
	private UUID billId;

	@Column(name = "service_account_id", nullable = false)
	private UUID serviceAccountId;

	@Column(name = "amount_paid", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountPaid;

	@Column(name = "card_last4", nullable = false, length = 4)
	private String cardLast4;

	@Column(name = "card_brand", nullable = false, length = 20)
	private String cardBrand;

	@Column(name = "authorization_code", nullable = false, length = 32)
	private String authorizationCode;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private PaymentStatus status;

	@Column(name = "paid_at", nullable = false)
	private Instant paidAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	/**
	 * Constructor sin argumentos requerido por JPA para la instanciación de la entidad.
	 */
	protected Payment() {
	}

	/**
	 * Crea un registro de pago asociado a una factura y cuenta de servicio.
	 *
	 * @param billId identificador único de la factura pagada
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @param amountPaid importe pagado, precisión {@code (12, 2)}
	 * @param cardLast4 últimos 4 dígitos de la tarjeta utilizada; nunca el PAN completo
	 * @param cardBrand marca o franquicia de la tarjeta (máximo 20 caracteres)
	 * @param authorizationCode código de autorización emitido por la pasarela de pagos (máximo 32 caracteres)
	 * @param status estado del pago ({@link PaymentStatus})
	 * @param paidAt instante en que se efectuó el pago
	 * @param createdAt instante de creación del registro, o {@code null} para asignarlo automáticamente al persistir
	 */
	public Payment(
		UUID billId,
		UUID serviceAccountId,
		BigDecimal amountPaid,
		String cardLast4,
		String cardBrand,
		String authorizationCode,
		PaymentStatus status,
		Instant paidAt,
		Instant createdAt
	) {
		this.billId = billId;
		this.serviceAccountId = serviceAccountId;
		this.amountPaid = amountPaid;
		this.cardLast4 = cardLast4;
		this.cardBrand = cardBrand;
		this.authorizationCode = authorizationCode;
		this.status = status;
		this.paidAt = paidAt;
		this.createdAt = createdAt;
	}

	@PrePersist
	void onPrePersist() {
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
	}

	/**
	 * Obtiene el identificador único generado para el pago.
	 *
	 * @return UUID del pago, o {@code null} si aún no ha sido persistido
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Obtiene el identificador de la factura a la que corresponde este pago.
	 *
	 * @return UUID de la factura
	 */
	public UUID getBillId() {
		return billId;
	}

	/**
	 * Obtiene el identificador de la cuenta de servicio eléctrica asociada al pago.
	 *
	 * @return UUID de la cuenta de servicio
	 */
	public UUID getServiceAccountId() {
		return serviceAccountId;
	}

	/**
	 * Obtiene el importe cobrado en la transacción.
	 *
	 * @return monto pagado
	 */
	public BigDecimal getAmountPaid() {
		return amountPaid;
	}

	/**
	 * Obtiene los últimos 4 dígitos de la tarjeta con la que se realizó el pago.
	 *
	 * @return cadena de 4 dígitos de la tarjeta
	 */
	public String getCardLast4() {
		return cardLast4;
	}

	/**
	 * Obtiene la marca comercial de la tarjeta empleada en el pago.
	 *
	 * @return marca de la tarjeta
	 */
	public String getCardBrand() {
		return cardBrand;
	}

	/**
	 * Obtiene el código de autorización devuelto por la pasarela de pagos.
	 *
	 * @return código de autorización
	 */
	public String getAuthorizationCode() {
		return authorizationCode;
	}

	/**
	 * Obtiene el estado actual del pago.
	 *
	 * @return estado del pago ({@link PaymentStatus})
	 */
	public PaymentStatus getStatus() {
		return status;
	}

	/**
	 * Actualiza el estado del pago.
	 *
	 * @param status nuevo estado del pago ({@link PaymentStatus})
	 */
	public void setStatus(PaymentStatus status) {
		this.status = status;
	}

	/**
	 * Obtiene la fecha y hora en que se registró el cobro.
	 *
	 * @return instante del pago en UTC
	 */
	public Instant getPaidAt() {
		return paidAt;
	}

	/**
	 * Obtiene la marca temporal inmutable de creación del registro en base de datos.
	 *
	 * @return instante de creación en UTC
	 */
	public Instant getCreatedAt() {
		return createdAt;
	}
}
