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

/**
 * Entidad JPA mapeada a la tabla {@code service_accounts} (con índice {@code idx_service_accounts_customer_id}
 * sobre {@code customer_id}) que representa una cuenta de suministro eléctrico vinculada a un {@link Customer}.
 * <p>
 * La asociación con el titular es obligatoria y de carga perezosa ({@code FetchType.LAZY}). Tanto
 * {@code serviceNumber} (máximo 20 caracteres) como {@code meterNumber} (máximo 30 caracteres) poseen restricción de
 * unicidad en base de datos. La fecha {@code createdAt} es inmutable y, si es {@code null}, se inicializa en
 * {@code @PrePersist} con {@link Instant#now()}.
 */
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

	/**
	 * Constructor sin argumentos requerido por JPA para la instanciación de la entidad.
	 */
	protected ServiceAccount() {
	}

	/**
	 * Crea una nueva cuenta de servicio eléctrico asociada a un titular existente.
	 *
	 * @param customer titular propietario de la cuenta; obligatorio
	 * @param serviceNumber número de servicio único identificador del suministro; obligatorio, máximo 20 caracteres
	 * @param meterNumber número de serie único del medidor instalado; obligatorio, máximo 30 caracteres
	 * @param tariffCode clave de la tarifa eléctrica aplicable; obligatoria, máximo 20 caracteres
	 * @param active indica si la cuenta de servicio se encuentra activa
	 * @param createdAt instante de creación del registro, o {@code null} para asignarlo automáticamente al persistir
	 */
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

	/**
	 * Obtiene el identificador único generado para la cuenta de servicio.
	 *
	 * @return UUID de la cuenta de servicio, o {@code null} si aún no ha sido persistida
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Obtiene el titular propietario de esta cuenta de servicio.
	 *
	 * @return entidad {@link Customer} asociada mediante relación {@code ManyToOne} perezosa
	 */
	public Customer getCustomer() {
		return customer;
	}

	/**
	 * Obtiene el número de servicio único asignado al contrato eléctrico.
	 *
	 * @return número de servicio
	 */
	public String getServiceNumber() {
		return serviceNumber;
	}

	/**
	 * Obtiene el número de serie único del medidor eléctrico vinculado a la cuenta.
	 *
	 * @return número de medidor
	 */
	public String getMeterNumber() {
		return meterNumber;
	}

	/**
	 * Obtiene la clave de tarifa eléctrica configurada para la cuenta.
	 *
	 * @return código de tarifa
	 */
	public String getTariffCode() {
		return tariffCode;
	}

	/**
	 * Indica si la cuenta de servicio eléctrico está activa.
	 *
	 * @return {@code true} si la cuenta está activa; {@code false} en caso contrario
	 */
	public boolean isActive() {
		return active;
	}

	/**
	 * Actualiza el indicador de actividad de la cuenta de servicio.
	 *
	 * @param active {@code true} para marcar la cuenta como activa o {@code false} para inactiva
	 */
	public void setActive(boolean active) {
		this.active = active;
	}

	/**
	 * Obtiene la marca temporal inmutable de creación de la cuenta de servicio.
	 *
	 * @return instante de creación en UTC
	 */
	public Instant getCreatedAt() {
		return createdAt;
	}
}
