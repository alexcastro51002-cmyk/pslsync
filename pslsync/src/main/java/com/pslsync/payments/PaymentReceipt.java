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

	protected PaymentReceipt() {
	}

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

	public UUID getId() {
		return id;
	}

	public Payment getPayment() {
		return payment;
	}

	public String getReceiptFolio() {
		return receiptFolio;
	}

	public String getCustomerNameSnapshot() {
		return customerNameSnapshot;
	}

	public String getServiceNumberSnapshot() {
		return serviceNumberSnapshot;
	}

	public String getBillingPeriodSnapshot() {
		return billingPeriodSnapshot;
	}

	public BigDecimal getConsumedKwhSnapshot() {
		return consumedKwhSnapshot;
	}

	public BigDecimal getAmountPaid() {
		return amountPaid;
	}

	public String getCardLast4() {
		return cardLast4;
	}

	public Instant getIssuedAt() {
		return issuedAt;
	}
}
