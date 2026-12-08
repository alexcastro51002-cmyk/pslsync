package com.pslsync.customers;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de dominio encargado de la consulta de clientes y sus cuentas de servicio eléctrico.
 */
@Service
public class CustomerService {

	private final ServiceAccountRepository serviceAccountRepository;

	/**
	 * Inicializa el servicio con el repositorio de cuentas de servicio.
	 *
	 * @param serviceAccountRepository repositorio para consultar cuentas por número de servicio
	 */
	public CustomerService(ServiceAccountRepository serviceAccountRepository) {
		this.serviceAccountRepository = serviceAccountRepository;
	}

	/**
	 * Realiza una búsqueda incremental por prefijo sobre el número de servicio en una transacción de solo lectura.
	 * <p>
	 * Invariantes de negocio:
	 * <ul>
	 *   <li>Si {@code query} es {@code null} o está en blanco ({@link String#isBlank()}), devuelve una lista vacía sin
	 *       ejecutar consultas a base de datos.</li>
	 *   <li>Aplica {@link String#trim()} sobre {@code query} antes de buscar coincidencias por prefijo.</li>
	 *   <li>Ordena los resultados ascendentemente por número de servicio y los acota a un máximo de 15 registros
	 *       mediante {@code PageRequest.of(0, 15)}.</li>
	 * </ul>
	 *
	 * @param query texto o prefijo del número de servicio a buscar
	 * @return lista de hasta 15 {@link ServiceAccountSummary} coincidentes ordenados por número de servicio, o lista
	 *         vacía si la consulta es nula o en blanco
	 */
	@Transactional(readOnly = true)
	public List<ServiceAccountSummary> buscarPorNumeroServicio(String query) {
		if (query == null || query.isBlank()) {
			return List.of();
		}
		return serviceAccountRepository
			.findByServiceNumberStartingWithOrderByServiceNumberAsc(query.trim(), PageRequest.of(0, 15))
			.stream()
			.map(CustomerService::toSummary)
			.toList();
	}

	/**
	 * Lista todas las cuentas de servicio asociadas a un cliente en una transacción de solo lectura.
	 * <p>
	 * Invariantes de negocio:
	 * <ul>
	 *   <li>Si {@code customerId} es {@code null}, devuelve una lista vacía sin ejecutar consultas a base de datos.</li>
	 *   <li>Si el cliente no existe o no tiene cuentas asociadas, devuelve una lista vacía.</li>
	 * </ul>
	 *
	 * @param customerId identificador único del cliente titular
	 * @return lista de {@link ServiceAccountSummary} pertenecientes al cliente, o lista vacía si {@code customerId}
	 *         es {@code null} o no tiene cuentas asociadas
	 */
	@Transactional(readOnly = true)
	public List<ServiceAccountSummary> listarCuentasPorCliente(UUID customerId) {
		if (customerId == null) {
			return List.of();
		}
		return serviceAccountRepository
			.findByCustomerId(customerId)
			.stream()
			.map(CustomerService::toSummary)
			.toList();
	}

	private static ServiceAccountSummary toSummary(ServiceAccount account) {
		Customer customer = account.getCustomer();
		return new ServiceAccountSummary(
			account.getId(),
			customer.getId(),
			customer.getFullName(),
			customer.getAddress(),
			account.getServiceNumber(),
			account.getMeterNumber(),
			account.getTariffCode(),
			account.isActive()
		);
	}
}
