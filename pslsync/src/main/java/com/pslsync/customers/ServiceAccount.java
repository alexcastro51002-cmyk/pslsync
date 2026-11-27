package com.pslsync.customers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
	name = "service_accounts",
	indexes = @Index(name = "idx_service_accounts_customer_id", columnList = "customer_id")
)
public class ServiceAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Column(name = "service_number", nullable = false, unique = true, length = 20)
	private String serviceNumber;

	@Column(name = "meter_number", nullable = false, unique = true, length = 30)
	private String meterNumber;

	@Column(name = "tariff_code", nullable = false, length = 20)
	private String tariffCode;

	@Column(name = "active", nullable = false)
	private boolean active;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected ServiceAccount() {
	}

	public ServiceAccount(
		Customer customer,
		String serviceNumber,
		String meterNumber,
		String tariffCode,
		boolean active,
		Instant createdAt
	) {
		this.customer = customer;
		this.serviceNumber = serviceNumber;
		this.meterNumber = meterNumber;
		this.tariffCode = tariffCode;
		this.active = active;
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

	public Customer getCustomer() {
		return customer;
	}

	public String getServiceNumber() {
		return serviceNumber;
	}

	public String getMeterNumber() {
		return meterNumber;
	}

	public String getTariffCode() {
		return tariffCode;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
