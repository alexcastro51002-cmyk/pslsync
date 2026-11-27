package com.pslsync.billing;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumptionBillRepository extends JpaRepository<ConsumptionBill, UUID> {

	Optional<ConsumptionBill> findByServiceAccountIdAndBillingPeriod(UUID serviceAccountId, String billingPeriod);

	List<ConsumptionBill> findByServiceAccountIdOrderByDueDateDesc(UUID serviceAccountId);

	Optional<ConsumptionBill> findFirstByServiceAccountIdAndStatusInOrderByDueDateDesc(
		UUID serviceAccountId,
		Collection<BillStatus> statuses
	);

	Optional<ConsumptionBill> findFirstByServiceAccountIdOrderByPeriodEndDesc(UUID serviceAccountId);
}
