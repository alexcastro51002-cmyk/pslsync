package com.pslsync.customers;

import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST expuesto bajo {@code /api/customers} para la búsqueda y consulta de cuentas de servicio eléctrico y sus titulares.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;

	/**
	 * Crea el controlador inyectando el servicio de clientes.
	 *
	 * @param customerService servicio encargado de resolver las búsquedas de cuentas de servicio
	 */
	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	/**
	 * Busca cuentas de servicio eléctrico cuyo número comience por el criterio recibido en el parámetro {@code q}.
	 * <p>
	 * Expone el endpoint {@code GET /api/customers/search}. Cuando {@code q} se omite, toma cadena vacía por defecto
	 * y retorna HTTP {@code 200 OK} con una lista vacía.
	 *
	 * @param query prefijo del número de servicio proporcionado en el parámetro de consulta {@code q} (por defecto {@code ""})
	 * @return respuesta HTTP {@code 200 OK} con la lista de hasta 15 {@link ServiceAccountSummary} coincidentes
	 */
	@GetMapping("/search")
	public ResponseEntity<List<ServiceAccountSummary>> buscar(
		@RequestParam(name = "q", defaultValue = "") String query
	) {
		return ResponseEntity.ok(customerService.buscarPorNumeroServicio(query));
	}

	/**
	 * Lista todas las cuentas de servicio eléctrico asociadas al cliente indicado.
	 * <p>
	 * Expone el endpoint {@code GET /api/customers/{customerId}/accounts}. Si el cliente no existe o no tiene
	 * cuentas asociadas, retorna HTTP {@code 200 OK} con una lista vacía.
	 *
	 * @param customerId identificador único del cliente titular recibido en la ruta
	 * @return respuesta HTTP {@code 200 OK} con la lista de {@link ServiceAccountSummary} pertenecientes al cliente
	 */
	@GetMapping("/{customerId}/accounts")
	public ResponseEntity<List<ServiceAccountSummary>> listarCuentasPorCliente(
		@PathVariable UUID customerId
	) {
		return ResponseEntity.ok(customerService.listarCuentasPorCliente(customerId));
	}
}
