package com.pslsync.customers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceAccountRepository extends JpaRepository<ServiceAccount, UUID> {

	Optional<ServiceAccount> findByServiceNumber(String serviceNumber);

	@EntityGraph(attributePaths = "customer")
	List<ServiceAccount> findByServiceNumberStartingWithOrderByServiceNumberAsc(String prefix, Pageable pageable);

	List<ServiceAccount> findByCustomerId(UUID customerId);
}
