package com.pslsync.payments;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de dominio encargado de procesar pagos de facturas eléctricas, emitir comprobantes y consultar recibos
 * por folio.
 */
@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final PaymentReceiptRepository paymentReceiptRepository;
	private final PaymentGateway paymentGateway;

	/**
	 * Inicializa el servicio de pagos con sus repositorios y la pasarela de autorización.
	 *
	 * @param paymentRepository repositorio para persistir y verificar pagos
	 * @param paymentReceiptRepository repositorio para persistir y consultar comprobantes de pago
	 * @param paymentGateway pasarela encargada de autorizar el cargo
	 */
	public PaymentService(
		PaymentRepository paymentRepository,
		PaymentReceiptRepository paymentReceiptRepository,
		PaymentGateway paymentGateway
	) {
		this.paymentRepository = paymentRepository;
		this.paymentReceiptRepository = paymentReceiptRepository;
		this.paymentGateway = paymentGateway;
	}

	/**
	 * Procesa de forma transaccional el cobro de una factura, persiste el {@link Payment} aprobado y genera su
	 * {@link PaymentReceipt} con instantáneas de los datos del servicio.
	 * <p>
	 * Invariantes de negocio y seguridad:
	 * <ul>
	 *   <li>Verifica previamente mediante {@link PaymentRepository#existsByBillIdAndStatus(UUID, PaymentStatus)} si
	 *       la factura ya cuenta con un pago {@link PaymentStatus#APPROVED}; en caso afirmativo lanza
	 *       {@link FacturaYaPagadaException} antes de invocar a {@link PaymentGateway}.</li>
	 *   <li>Por seguridad, este método nunca recibe ni persiste el PAN completo ni el CVV de la tarjeta; únicamente
	 *       utiliza y almacena {@code cardLast4} y {@code cardBrand}.</li>
	 *   <li>Registra un único instante {@link Instant#now()} compartido para {@code paidAt}, {@code createdAt} e
	 *       {@code issuedAt}, persiste el pago con estado {@link PaymentStatus#APPROVED} y construye el folio del
	 *       recibo con el formato {@code REC-} seguido del UUID del pago sin guiones y en mayúsculas.</li>
	 * </ul>
	 *
	 * @param billId identificador único de la factura a liquidar
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @param amountPaid importe pagado en la transacción
	 * @param cardLast4 últimos 4 dígitos de la tarjeta; nunca se recibe ni se persiste PAN completo ni CVV
	 * @param cardBrand marca comercial de la tarjeta
	 * @param customerName nombre del titular capturado en la instantánea del comprobante
	 * @param serviceNumber número de servicio capturado en la instantánea del comprobante
	 * @param billingPeriod periodo facturado capturado en la instantánea del comprobante
	 * @param consumedKwh consumo en kWh capturado en la instantánea del comprobante
	 * @return entidad {@link PaymentReceipt} persistida con el folio asignado y su {@link Payment} asociado
	 * @throws FacturaYaPagadaException si ya existe un pago con estado {@link PaymentStatus#APPROVED} para
	 *                                  {@code billId}
	 */
	@Transactional
	public PaymentReceipt procesarPago(
		UUID billId,
		UUID serviceAccountId,
		BigDecimal amountPaid,
		String cardLast4,
		String cardBrand,
		String customerName,
		String serviceNumber,
		String billingPeriod,
		BigDecimal consumedKwh
	) {
		if (paymentRepository.existsByBillIdAndStatus(billId, PaymentStatus.APPROVED)) {
			throw new FacturaYaPagadaException(billId);
		}
		String authorizationCode = paymentGateway.autorizarCargo(billId, cardLast4, cardBrand, amountPaid);
		Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
		Payment savedPayment = paymentRepository.save(new Payment(
			billId,
			serviceAccountId,
			amountPaid,
			cardLast4,
			cardBrand,
			authorizationCode,
			PaymentStatus.APPROVED,
			now,
			now
		));
		String receiptFolio = "REC-" + savedPayment.getId().toString().replace("-", "").toUpperCase(Locale.ROOT);
		return paymentReceiptRepository.save(new PaymentReceipt(
			savedPayment,
			receiptFolio,
			customerName,
			serviceNumber,
			billingPeriod,
			consumedKwh,
			amountPaid,
			cardLast4,
			now
		));
	}

	/**
	 * Registra un pago a partir de la solicitud recibida delegando en
	 * {@link #procesarPago(UUID, UUID, BigDecimal, String, String, String, String, String, BigDecimal)} y proyecta el
	 * comprobante generado en un {@link PaymentReceiptView}.
	 *
	 * @param request datos de entrada del pago sin PAN completo ni CVV
	 * @return vista inmutable {@link PaymentReceiptView} del comprobante emitido
	 * @throws FacturaYaPagadaException si la factura indicada en {@code request} ya tiene un pago aprobado
	 */
	@Transactional
	public PaymentReceiptView registrarPago(CreatePaymentRequest request) {
		PaymentReceipt receipt = procesarPago(
			request.billId(),
			request.serviceAccountId(),
			request.amountPaid(),
			request.cardLast4(),
			request.cardBrand(),
			request.customerName(),
			request.serviceNumber(),
			request.billingPeriod(),
			request.consumedKwh()
		);
		return toReceiptView(receipt);
	}

	/**
	 * Consulta un comprobante de pago por su folio único dentro de una transacción de solo lectura.
	 *
	 * @param receiptFolio folio único del comprobante a consultar
	 * @return {@link Optional} con el {@link PaymentReceiptView} correspondiente, o vacío si no existe
	 */
	@Transactional(readOnly = true)
	public Optional<PaymentReceiptView> consultarReciboPorFolio(String receiptFolio) {
		return paymentReceiptRepository.findByReceiptFolio(receiptFolio)
			.map(PaymentService::toReceiptView);
	}

	private static PaymentReceiptView toReceiptView(PaymentReceipt receipt) {
		Payment payment = receipt.getPayment();
		return new PaymentReceiptView(
			receipt.getId(),
			payment.getId(),
			payment.getBillId(),
			payment.getServiceAccountId(),
			receipt.getReceiptFolio(),
			receipt.getCustomerNameSnapshot(),
			receipt.getServiceNumberSnapshot(),
			receipt.getBillingPeriodSnapshot(),
			receipt.getConsumedKwhSnapshot(),
			receipt.getAmountPaid(),
			receipt.getCardLast4(),
			payment.getCardBrand(),
			payment.getAuthorizationCode(),
			receipt.getIssuedAt()
		);
	}
}
