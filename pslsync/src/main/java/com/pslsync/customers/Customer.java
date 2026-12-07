package com.pslsync.customers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA mapeada a la tabla {@code customers} que representa al titular de una o más cuentas de servicio eléctrico.
 * <p>
 * El identificador {@code id} se genera automáticamente como {@link UUID} y la fecha de creación {@code createdAt}
 * es inmutable ({@code updatable = false}); si llega como {@code null} al persistir, el callback {@code @PrePersist}
 * la inicializa con {@link Instant#now()}.
 */
@Entity
@Table(name = "customers")
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "full_name", nullable = false, length = 150)
	private String fullName;

	@Column(name = "email", length = 150)
	private String email;

	@Column(name = "phone", length = 30)
	private String phone;

	@Column(name = "address", nullable = false, length = 255)
	private String address;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	/**
	 * Constructor sin argumentos requerido por JPA para la instanciación de la entidad.
	 */
	protected Customer() {
	}

	/**
	 * Crea un nuevo titular de servicio eléctrico con sus datos de contacto y domicilio.
	 *
	 * @param fullName nombre completo del cliente; obligatorio y con longitud máxima de 150 caracteres
	 * @param email correo electrónico de contacto; opcional y con longitud máxima de 150 caracteres
	 * @param phone teléfono de contacto; opcional y con longitud máxima de 30 caracteres
	 * @param address domicilio del titular; obligatorio y con longitud máxima de 255 caracteres
	 * @param createdAt instante de creación del registro, o {@code null} para asignarlo automáticamente al persistir
	 */
	public Customer(String fullName, String email, String phone, String address, Instant createdAt) {
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.address = address;
		this.createdAt = createdAt;
	}

	@PrePersist
	void onPrePersist() {
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
	}

	/**
	 * Obtiene el identificador único generado para el cliente.
	 *
	 * @return UUID del cliente, o {@code null} si la entidad aún no ha sido persistida
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Obtiene el nombre completo del titular.
	 *
	 * @return nombre completo del cliente
	 */
	public String getFullName() {
		return fullName;
	}

	/**
	 * Actualiza el nombre completo del titular.
	 *
	 * @param fullName nuevo nombre completo (obligatorio en base de datos, máximo 150 caracteres)
	 */
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	/**
	 * Obtiene el correo electrónico registrado para el titular.
	 *
	 * @return correo electrónico del cliente, o {@code null} si no se registró
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Actualiza el correo electrónico del titular.
	 *
	 * @param email nuevo correo electrónico (opcional, máximo 150 caracteres)
	 */
	public void setEmail(String email) {
		this.email = email;
	}

	/**
	 * Obtiene el número telefónico de contacto del titular.
	 *
	 * @return teléfono del cliente, o {@code null} si no se registró
	 */
	public String getPhone() {
		return phone;
	}

	/**
	 * Actualiza el número telefónico de contacto del titular.
	 *
	 * @param phone nuevo número telefónico (opcional, máximo 30 caracteres)
	 */
	public void setPhone(String phone) {
		this.phone = phone;
	}

	/**
	 * Obtiene el domicilio asociado al titular.
	 *
	 * @return dirección del cliente
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Actualiza el domicilio asociado al titular.
	 *
	 * @param address nueva dirección del cliente (obligatoria en base de datos, máximo 255 caracteres)
	 */
	public void setAddress(String address) {
		this.address = address;
	}

	/**
	 * Obtiene la marca temporal inmutable de creación del registro del cliente.
	 *
	 * @return instante de creación en UTC
	 */
	public Instant getCreatedAt() {
		return createdAt;
	}
}
