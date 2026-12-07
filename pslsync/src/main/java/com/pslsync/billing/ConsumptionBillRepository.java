package com.pslsync.billing;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para consultar facturas de consumo eléctrico ({@link ConsumptionBill}).
 */
public interface ConsumptionBillRepository extends JpaRepository<ConsumptionBill, UUID> {

	/**
	 * Busca la factura única asociada a una cuenta de servicio y un periodo de facturación específicos.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @param billingPeriod etiqueta exacta del periodo de facturación
	 * @return {@link Optional} con la factura encontrada, o vacío si no existe registro para ese periodo
	 */
	Optional<ConsumptionBill> findByServiceAccountIdAndBillingPeriod(UUID serviceAccountId, String billingPeriod);

	/**
	 * Obtiene todas las facturas de una cuenta de servicio ordenadas de la fecha de vencimiento más reciente a la
	 * más antigua.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @return lista de facturas ordenadas por {@code dueDate} descendente
	 */
	List<ConsumptionBill> findByServiceAccountIdOrderByDueDateDesc(UUID serviceAccountId);

	/**
	 * Recupera la factura con fecha de vencimiento ({@code dueDate}) más reciente cuyo estado pertenezca a la
	 * colección indicada.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @param statuses colección de estados elegibles (por ejemplo, {@link BillStatus#PENDING} y
	 *                 {@link BillStatus#OVERDUE})
	 * @return {@link Optional} con la factura coincidente más reciente por vencimiento, o vacío si no hay ninguna
	 */
	Optional<ConsumptionBill> findFirstByServiceAccountIdAndStatusInOrderByDueDateDesc(
		UUID serviceAccountId,
		Collection<BillStatus> statuses
	);

	/**
	 * Recupera la factura más reciente de una cuenta de servicio según la fecha de cierre de periodo
	 * ({@code periodEnd}), independientemente de su estado.
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio
	 * @return {@link Optional} con la factura cuyo {@code periodEnd} es mayor, o vacío si la cuenta no tiene facturas
	 */
	Optional<ConsumptionBill> findFirstByServiceAccountIdOrderByPeriodEndDesc(UUID serviceAccountId);
}
