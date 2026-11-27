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

	protected Payment() {
	}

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

	public UUID getId() {
		return id;
	}

	public UUID getBillId() {
		return billId;
	}

	public UUID getServiceAccountId() {
		return serviceAccountId;
	}

	public BigDecimal getAmountPaid() {
		return amountPaid;
	}

	public String getCardLast4() {
		return cardLast4;
	}

	public String getCardBrand() {
		return cardBrand;
	}

	public String getAuthorizationCode() {
		return authorizationCode;
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}

	public Instant getPaidAt() {
		return paidAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
