package com.pslsync.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pslsync.talleres.PslsyncApplication;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class CustomersRepositoryTest {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ServiceAccountRepository serviceAccountRepository;

	@Test
	void savesCustomerAndSearchesAccountsByServiceNumberPrefix() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer ana = customerRepository.saveAndFlush(
			new Customer("Ana López", "ana@example.com", "6441002000", "Av. Hidalgo 101", now)
		);
		Customer carlos = customerRepository.saveAndFlush(
			new Customer("Carlos Ruiz", null, null, "Calle Morelos 202", now)
		);

		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(ana, "408120001901", "MED-001", "DAC", true, now)
		);
		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "408120004412", "MED-002", "01", true, now)
		);
		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "999000001111", "MED-003", "01", true, now)
		);

		List<ServiceAccount> matches = serviceAccountRepository
			.findByServiceNumberStartingWithOrderByServiceNumberAsc("40812", PageRequest.of(0, 15));

		assertThat(matches)
			.extracting(ServiceAccount::getServiceNumber)
			.containsExactly("408120001901", "408120004412");
		assertThat(matches.getFirst().getCustomer().getFullName()).isEqualTo("Ana López");
		assertThat(serviceAccountRepository.findByCustomerId(carlos.getId())).hasSize(2);
	}

	@Test
	void enforcesUniqueServiceNumber() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer customer = customerRepository.saveAndFlush(
			new Customer("Elena Vega", null, null, "Blvd. Kino 55", now)
		);

		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(customer, "408120009877", "MED-100", "01", true, now)
		);

		ServiceAccount duplicate = new ServiceAccount(customer, "408120009877", "MED-101", "01", true, now);
		assertThatThrownBy(() -> serviceAccountRepository.saveAndFlush(duplicate))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}
