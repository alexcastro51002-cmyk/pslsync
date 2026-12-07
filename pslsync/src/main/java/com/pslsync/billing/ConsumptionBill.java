package com.pslsync.billing;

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
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidad JPA mapeada a la tabla {@code consumption_bills} que representa el recibo de consumo eléctrico
 * correspondiente a un periodo de facturación de una cuenta de servicio.
 * <p>
 * Invariantes de persistencia y dominio:
 * <ul>
 *   <li>Restricción de unicidad {@code uq_consumption_bills_account_period} sobre
 *       {@code (service_account_id, billing_period)}: solo puede existir una factura por cuenta y periodo.</li>
 *   <li>Índice {@code idx_consumption_bills_account_status_due} sobre {@code (service_account_id, status, due_date)}
 *       para optimizar la consulta de adeudos abiertos.</li>
 *   <li>Precisiones decimales: lecturas y consumo en kWh con escala {@code (10, 2)}, tarifa con {@code (10, 4)} e
 *       importe adeudado con {@code (12, 2)}.</li>
 *   <li>{@code createdAt} es inmutable ({@code updatable = false}) y, si llega como {@code null}, el callback
 *       {@code @PrePersist} lo inicializa con {@link Instant#now()}.</li>
 * </ul>
 */
@Entity
@Table(
	name = "consumption_bills",
	uniqueConstraints = @UniqueConstraint(
		name = "uq_consumption_bills_account_period",
		columnNames = {"service_account_id", "billing_period"}
	),
	indexes = @Index(
		name = "idx_consumption_bills_account_status_due",
		columnList = "service_account_id, status, due_date"
	)
)
public class ConsumptionBill {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "service_account_id", nullable = false)
	private UUID serviceAccountId;

	@Column(name = "billing_period", nullable = false, length = 20)
	private String billingPeriod;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "period_end", nullable = false)
	private LocalDate periodEnd;

	@Column(name = "previous_reading_kwh", nullable = false, precision = 10, scale = 2)
	private BigDecimal previousReadingKwh;

	@Column(name = "current_reading_kwh", nullable = false, precision = 10, scale = 2)
	private BigDecimal currentReadingKwh;

	@Column(name = "consumed_kwh", nullable = false, precision = 10, scale = 2)
	private BigDecimal consumedKwh;

	@Column(name = "tariff_rate", nullable = false, precision = 10, scale = 4)
	private BigDecimal tariffRate;

	@Column(name = "amount_due", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountDue;

	@Column(name = "due_date", nullable = false)
	private LocalDate dueDate;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private BillStatus status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	/**
	 * Constructor sin argumentos requerido por JPA para la instanciación de la entidad.
	 */
	protected ConsumptionBill() {
	}

	/**
	 * Crea una factura de consumo eléctrico para una cuenta y periodo determinados.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio facturada
	 * @param billingPeriod etiqueta del periodo facturado (máximo 20 caracteres, único por cuenta)
	 * @param periodStart fecha de inicio del periodo de consumo
	 * @param periodEnd fecha de cierre del periodo de consumo
	 * @param previousReadingKwh lectura anterior del medidor en kWh, precisión {@code (10, 2)}
	 * @param currentReadingKwh lectura actual del medidor en kWh, precisión {@code (10, 2)}
	 * @param consumedKwh energía consumida en el periodo en kWh, precisión {@code (10, 2)}
	 * @param tariffRate tarifa unitaria aplicada, precisión {@code (10, 4)}
	 * @param amountDue importe total adeudado en la factura, precisión {@code (12, 2)}
	 * @param dueDate fecha límite de pago
	 * @param status estado inicial de la factura ({@link BillStatus})
	 * @param createdAt instante de creación del registro, o {@code null} para asignarlo automáticamente al persistir
	 */
	public ConsumptionBill(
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
		BillStatus status,
		Instant createdAt
	) {
		this.serviceAccountId = serviceAccountId;
		this.billingPeriod = billingPeriod;
		this.periodStart = periodStart;
		this.periodEnd = periodEnd;
		this.previousReadingKwh = previousReadingKwh;
		this.currentReadingKwh = currentReadingKwh;
		this.consumedKwh = consumedKwh;
		this.tariffRate = tariffRate;
		this.amountDue = amountDue;
		this.dueDate = dueDate;
		this.status = status;
		this.createdAt = createdAt;
	}

	@PrePersist
	void onPrePersist() {
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
	}

	/**
	 * Obtiene el identificador único generado para la factura.
	 *
	 * @return UUID de la factura, o {@code null} si aún no ha sido persistida
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Obtiene el identificador de la cuenta de servicio a la que pertenece la factura.
	 *
	 * @return UUID de la cuenta de servicio
	 */
	public UUID getServiceAccountId() {
		return serviceAccountId;
	}

	/**
	 * Obtiene el código o nombre del periodo de facturación.
	 *
	 * @return periodo de facturación
	 */
	public String getBillingPeriod() {
		return billingPeriod;
	}

	/**
	 * Obtiene la fecha inicial del periodo de consumo medido.
	 *
	 * @return fecha de inicio del periodo
	 */
	public LocalDate getPeriodStart() {
		return periodStart;
	}

	/**
	 * Obtiene la fecha final del periodo de consumo medido.
	 *
	 * @return fecha de fin del periodo
	 */
	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	/**
	 * Obtiene la lectura acumulada del medidor registrada al cierre del periodo anterior.
	 *
	 * @return lectura previa en kWh
	 */
	public BigDecimal getPreviousReadingKwh() {
		return previousReadingKwh;
	}

	/**
	 * Obtiene la lectura acumulada del medidor registrada al cierre del periodo actual.
	 *
	 * @return lectura actual en kWh
	 */
	public BigDecimal getCurrentReadingKwh() {
		return currentReadingKwh;
	}

	/**
	 * Obtiene el consumo eléctrico facturado durante el periodo.
	 *
	 * @return consumo en kWh
	 */
	public BigDecimal getConsumedKwh() {
		return consumedKwh;
	}

	/**
	 * Obtiene la tarifa unitaria aplicada al consumo del periodo.
	 *
	 * @return tarifa aplicada
	 */
	public BigDecimal getTariffRate() {
		return tariffRate;
	}

	/**
	 * Obtiene el importe total a pagar por la factura.
	 *
	 * @return monto adeudado
	 */
	public BigDecimal getAmountDue() {
		return amountDue;
	}

	/**
	 * Obtiene la fecha límite establecida para liquidar la factura sin vencimiento.
	 *
	 * @return fecha de vencimiento
	 */
	public LocalDate getDueDate() {
		return dueDate;
	}

	/**
	 * Obtiene el estado actual de la factura.
	 *
	 * @return estado de facturación ({@link BillStatus})
	 */
	public BillStatus getStatus() {
		return status;
	}

	/**
	 * Actualiza el estado de la factura (por ejemplo, al pasar a {@link BillStatus#PAID}).
	 *
	 * @param status nuevo estado de la factura
	 */
	public void setStatus(BillStatus status) {
		this.status = status;
	}

	/**
	 * Obtiene la marca temporal inmutable de creación del registro de factura.
	 *
	 * @return instante de creación en UTC
	 */
	public Instant getCreatedAt() {
		return createdAt;
	}

	/**
	 * Evalúa si esta factura puede liquidarse con la cuenta de servicio y el monto proporcionados.
	 * <p>
	 * Invariantes de negocio verificadas:
	 * <ul>
	 *   <li>{@code serviceAccountId} no es {@code null} y coincide exactamente con el {@code serviceAccountId} de la
	 *       factura.</li>
	 *   <li>Solo los estados {@link BillStatus#PENDING} y {@link BillStatus#OVERDUE} son pagables; una factura en
	 *       estado {@link BillStatus#PAID} nunca es pagable.</li>
	 *   <li>{@code monto} no es {@code null} y coincide en valor numérico exacto con el adeudo mediante
	 *       {@code amountDue.compareTo(monto) == 0}, lo que ignora diferencias de escala decimal en
	 *       {@link BigDecimal} y prohíbe pagos parciales o excedentes.</li>
	 * </ul>
	 *
	 * @param serviceAccountId identificador de la cuenta de servicio sobre la que se intenta aplicar el pago
	 * @param monto importe con el que se pretende liquidar la factura
	 * @return {@code true} si se cumplen simultáneamente las tres condiciones; {@code false} en caso contrario
	 */
	public boolean esPagableCon(UUID serviceAccountId, BigDecimal monto) {
		return perteneceALaCuenta(serviceAccountId)
			&& tieneEstadoPagable()
			&& coincideConImporteAdeudado(monto);
	}

	private boolean perteneceALaCuenta(UUID serviceAccountId) {
		return serviceAccountId != null && this.serviceAccountId.equals(serviceAccountId);
	}

	private boolean tieneEstadoPagable() {
		return this.status == BillStatus.PENDING || this.status == BillStatus.OVERDUE;
	}

	private boolean coincideConImporteAdeudado(BigDecimal monto) {
		return monto != null && this.amountDue.compareTo(monto) == 0;
	}
}
