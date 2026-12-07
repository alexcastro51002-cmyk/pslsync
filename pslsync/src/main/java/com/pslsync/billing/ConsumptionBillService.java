package com.pslsync.billing;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de dominio encargado de consultar los consumos eléctricos y adeudos vigentes de las cuentas de servicio.
 */
@Service
public class ConsumptionBillService {

	private static final List<BillStatus> OPEN_STATUSES = List.of(BillStatus.PENDING, BillStatus.OVERDUE);

	private final ConsumptionBillRepository consumptionBillRepository;

	/**
	 * Inicializa el servicio con el repositorio de facturas de consumo.
	 *
	 * @param consumptionBillRepository repositorio para consultar facturas por cuenta de servicio
	 */
	public ConsumptionBillService(ConsumptionBillRepository consumptionBillRepository) {
		this.consumptionBillRepository = consumptionBillRepository;
	}

	/**
	 * Consulta el resumen de la factura de consumo actual para una cuenta de servicio en una transacción de solo
	 * lectura.
	 * <p>
	 * Regla de selección aplicada:
	 * <ol>
	 *   <li>Prioriza la factura abierta (estado {@link BillStatus#PENDING} o {@link BillStatus#OVERDUE}) con fecha
	 *       límite de pago ({@code dueDate}) más reciente.</li>
	 *   <li>Si la cuenta no tiene facturas abiertas, devuelve la factura con fecha de fin de periodo
	 *       ({@code periodEnd}) más reciente sin importar su estado.</li>
	 * </ol>
	 *
	 * @param serviceAccountId identificador único de la cuenta de servicio a consultar
	 * @return {@link Optional} con el {@link ConsumptionBillSummary} seleccionado, o vacío si la cuenta no tiene
	 *         facturas registradas
	 */
	@Transactional(readOnly = true)
	public Optional<ConsumptionBillSummary> consultarConsumoActual(UUID serviceAccountId) {
		return consumptionBillRepository
			.findFirstByServiceAccountIdAndStatusInOrderByDueDateDesc(serviceAccountId, OPEN_STATUSES)
			.or(() -> consumptionBillRepository.findFirstByServiceAccountIdOrderByPeriodEndDesc(serviceAccountId))
			.map(ConsumptionBillService::toSummary);
	}

	private static ConsumptionBillSummary toSummary(ConsumptionBill bill) {
		return new ConsumptionBillSummary(
			bill.getId(),
			bill.getServiceAccountId(),
			bill.getBillingPeriod(),
			bill.getPeriodStart(),
			bill.getPeriodEnd(),
			bill.getPreviousReadingKwh(),
			bill.getCurrentReadingKwh(),
			bill.getConsumedKwh(),
			bill.getTariffRate(),
			bill.getAmountDue(),
			bill.getDueDate(),
			bill.getStatus()
		);
	}
}
