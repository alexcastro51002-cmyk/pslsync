package com.pslsync.billing;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controlador REST expuesto bajo {@code /api/billing} para consultar el consumo eléctrico y adeudo de una cuenta.
 */
@RestController
@RequestMapping("/api/billing")
public class ConsumptionBillController {

	private final ConsumptionBillService consumptionBillService;

	/**
	 * Crea el controlador inyectando el servicio de facturación de consumo.
	 *
	 * @param consumptionBillService servicio encargado de consultar el consumo actual por cuenta
	 */
	public ConsumptionBillController(ConsumptionBillService consumptionBillService) {
		this.consumptionBillService = consumptionBillService;
	}

	/**
	 * Obtiene la factura de consumo actual o más reciente de la cuenta de servicio indicada.
	 * <p>
	 * Expone el endpoint {@code GET /api/billing/accounts/{serviceAccountId}/consumption}.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio recibido en la ruta
	 * @return respuesta HTTP {@code 200 OK} con el {@link ConsumptionBillSummary} encontrado
	 * @throws ResponseStatusException con estado HTTP {@code 404 Not Found} cuando no existe consumo registrado para
	 *                                 {@code serviceAccountId}
	 */
	@GetMapping("/accounts/{serviceAccountId}/consumption")
	public ResponseEntity<ConsumptionBillSummary> consultarConsumo(@PathVariable UUID serviceAccountId) {
		return consumptionBillService.consultarConsumoActual(serviceAccountId)
			.map(ResponseEntity::ok)
			.orElseThrow(() -> new ResponseStatusException(
				HttpStatus.NOT_FOUND,
				"No se encontró consumo para la cuenta " + serviceAccountId
			));
	}
}
