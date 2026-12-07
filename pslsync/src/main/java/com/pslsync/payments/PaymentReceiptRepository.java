package com.pslsync.payments;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para consultar comprobantes de pago ({@link PaymentReceipt}).
 */
public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, UUID> {

	/**
	 * Busca un comprobante de pago por su folio único.
	 *
	 * @param receiptFolio folio único del comprobante
	 * @return {@link Optional} con el recibo encontrado, o vacío si no existe ningún comprobante con ese folio
	 */
	Optional<PaymentReceipt> findByReceiptFolio(String receiptFolio);

	/**
	 * Busca el comprobante único emitido para una transacción de pago específica.
	 *
	 * @param paymentId identificador único del {@link Payment} asociado
	 * @return {@link Optional} con el recibo encontrado, o vacío si el pago no tiene comprobante registrado
	 */
	Optional<PaymentReceipt> findByPaymentId(UUID paymentId);
}
