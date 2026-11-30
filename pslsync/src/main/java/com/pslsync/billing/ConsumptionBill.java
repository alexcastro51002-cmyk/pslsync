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

	protected ConsumptionBill() {
	}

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

	public UUID getId() {
		return id;
	}

	public UUID getServiceAccountId() {
		return serviceAccountId;
	}

	public String getBillingPeriod() {
		return billingPeriod;
	}

	public LocalDate getPeriodStart() {
		return periodStart;
	}

	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	public BigDecimal getPreviousReadingKwh() {
		return previousReadingKwh;
	}

	public BigDecimal getCurrentReadingKwh() {
		return currentReadingKwh;
	}

	public BigDecimal getConsumedKwh() {
		return consumedKwh;
	}

	public BigDecimal getTariffRate() {
		return tariffRate;
	}

	public BigDecimal getAmountDue() {
		return amountDue;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public BillStatus getStatus() {
		return status;
	}

	public void setStatus(BillStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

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
