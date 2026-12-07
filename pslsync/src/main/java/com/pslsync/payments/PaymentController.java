package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controlador REST expuesto bajo {@code /api/payments} para procesar pagos y consultar comprobantes emitidos.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;

	/**
	 * Crea el controlador inyectando el servicio de pagos.
	 *
	 * @param paymentService servicio encargado de procesar pagos y consultar recibos
	 */
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	/**
	 * Valida la solicitud de pago, registra el cobro de la factura y devuelve el comprobante emitido.
	 * <p>
	 * Expone el endpoint {@code POST /api/payments}. Antes de delegar en {@link PaymentService}, valida que
	 * {@code request}, {@code billId} y {@code serviceAccountId} no sean {@code null}; que
	 * {@code amountPaid > 0}; que {@code cardLast4} cumpla exactamente con 4 dígitos ({@code \d{4}}); que
	 * {@code cardBrand}, {@code customerName}, {@code serviceNumber} y {@code billingPeriod} no sean {@code null} ni
	 * estén en blanco; y que {@code consumedKwh >= 0}.
	 *
	 * @param request datos de la solicitud de pago (solo incluye {@code cardLast4} y {@code cardBrand}, nunca PAN
	 *                completo ni CVV)
	 * @return respuesta HTTP {@code 201 Created} con el {@link PaymentReceiptView} generado
	 * @throws ResponseStatusException con estado HTTP {@code 400 Bad Request} cuando la solicitud incumple alguna
	 *                                 regla de validación de entrada
	 * @throws FacturaYaPagadaException si la factura ya cuenta con un pago aprobado (traducida a HTTP
	 *                                  {@code 409 Conflict} por
	 *                                  {@link #manejarFacturaYaPagada(FacturaYaPagadaException)})
	 */
	@PostMapping
	public ResponseEntity<PaymentReceiptView> crearPago(@RequestBody CreatePaymentRequest request) {
		validarSolicitudPago(request);
		PaymentReceiptView receipt = paymentService.registrarPago(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(receipt);
	}

	/**
	 * Consulta el comprobante de pago correspondiente al folio especificado.
	 * <p>
	 * Expone el endpoint {@code GET /api/payments/receipts/{receiptFolio}}.
	 *
	 * @param receiptFolio folio único del comprobante recibido en la ruta
	 * @return respuesta HTTP {@code 200 OK} con el {@link PaymentReceiptView} encontrado
	 * @throws ResponseStatusException con estado HTTP {@code 404 Not Found} cuando no existe ningún recibo con
	 *                                 {@code receiptFolio}
	 */
	@GetMapping("/receipts/{receiptFolio}")
	public ResponseEntity<PaymentReceiptView> consultarRecibo(@PathVariable String receiptFolio) {
		return paymentService.consultarReciboPorFolio(receiptFolio)
			.map(ResponseEntity::ok)
			.orElseThrow(() -> new ResponseStatusException(
				HttpStatus.NOT_FOUND,
				"No se encontró el recibo " + receiptFolio
			));
	}

	/**
	 * Traduce la excepción {@link FacturaYaPagadaException} a una respuesta HTTP {@code 409 Conflict}.
	 *
	 * @param ex excepción lanzada al detectar un pago duplicado sobre una factura ya pagada
	 * @return respuesta HTTP {@code 409 Conflict} cuyo cuerpo es un mapa JSON con la clave {@code "message"} y el
	 *         detalle de {@code ex}
	 */
	@ExceptionHandler(FacturaYaPagadaException.class)
	public ResponseEntity<Map<String, String>> manejarFacturaYaPagada(FacturaYaPagadaException ex) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
			.body(Map.of("message", ex.getMessage()));
	}

	private static void validarSolicitudPago(CreatePaymentRequest request) {
		if (request == null
			|| request.billId() == null
			|| request.serviceAccountId() == null
			|| request.amountPaid() == null
			|| request.amountPaid().compareTo(BigDecimal.ZERO) <= 0
			|| request.cardLast4() == null
			|| !request.cardLast4().matches("\\d{4}")
			|| esBlanco(request.cardBrand())
			|| esBlanco(request.customerName())
			|| esBlanco(request.serviceNumber())
			|| esBlanco(request.billingPeriod())
			|| request.consumedKwh() == null
			|| request.consumedKwh().compareTo(BigDecimal.ZERO) < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud de pago inválida");
		}
	}

	private static boolean esBlanco(String valor) {
		return valor == null || valor.isBlank();
	}
}
