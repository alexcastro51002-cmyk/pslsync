package com.pslsync.customers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para consultar cuentas de servicio eléctrico ({@link ServiceAccount}).
 */
public interface ServiceAccountRepository extends JpaRepository<ServiceAccount, UUID> {

	/**
	 * Busca una cuenta de servicio mediante coincidencia exacta de su número de servicio.
	 *
	 * @param serviceNumber número de servicio único a localizar
	 * @return {@link Optional} con la cuenta encontrada, o vacío si no existe
	 */
	Optional<ServiceAccount> findByServiceNumber(String serviceNumber);

	/**
	 * Busca cuentas cuyo número de servicio comienza con el prefijo indicado, ordenadas ascendentemente por
	 * {@code serviceNumber} y paginadas según {@code pageable}.
	 * <p>
	 * Utiliza {@code @EntityGraph(attributePaths = "customer")} para precargar el titular {@link Customer} en la misma
	 * consulta y evitar el problema de consultas N+1 al construir resúmenes.
	 *
	 * @param prefix prefijo inicial del número de servicio
	 * @param pageable configuración de paginación y límite de resultados
	 * @return lista de cuentas coincidentes con su relación {@code customer} inicializada
	 */
	@EntityGraph(attributePaths = "customer")
	List<ServiceAccount> findByServiceNumberStartingWithOrderByServiceNumberAsc(String prefix, Pageable pageable);

	/**
	 * Recupera todas las cuentas de servicio pertenecientes a un cliente determinado.
	 *
	 * @param customerId identificador único del cliente titular
	 * @return lista de cuentas asociadas al cliente; vacía si no tiene ninguna
	 */
	List<ServiceAccount> findByCustomerId(UUID customerId);
}
