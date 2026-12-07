package com.pslsync.customers;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la gestión y consulta de entidades {@link Customer} identificadas mediante {@link UUID}.
 */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
}
