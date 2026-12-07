package com.pslsync.payments;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la gestión y consulta de transacciones de pago ({@link Payment}).
 */
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

	/**
	 * Verifica si existe al menos un pago registrado para una factura con un estado determinado.
	 *
	 * @param billId identificador único de la factura
	 * @param status estado del pago a verificar (por ejemplo, {@link PaymentStatus#APPROVED})
	 * @return {@code true} si existe al menos un pago coincidente; {@code false} en caso contrario
	 */
	boolean existsByBillIdAndStatus(UUID billId, PaymentStatus status);

	/**
	 * Recupera todos los pagos asociados a una factura específica.
	 *
	 * @param billId identificador único de la factura
	 * @return lista de pagos vinculados a {@code billId}; vacía si no existen registros
	 */
	List<Payment> findByBillId(UUID billId);

	/**
	 * Recupera el historial de pagos de una cuenta de servicio ordenado del más reciente al más antiguo según
	 * {@code paidAt}.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @return lista de pagos ordenados por {@code paidAt} descendente
	 */
	List<Payment> findByServiceAccountIdOrderByPaidAtDesc(UUID serviceAccountId);
}
