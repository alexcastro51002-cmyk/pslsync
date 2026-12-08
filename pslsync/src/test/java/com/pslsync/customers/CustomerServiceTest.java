package com.pslsync.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.pslsync.talleres.PslsyncApplication;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = PslsyncApplication.class)
class CustomerServiceTest {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ServiceAccountRepository serviceAccountRepository;

	@Test
	void buscarPorNumeroServicioRetornaListaVaciaCuandoQueryEsNullOBlanco() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer ana = customerRepository.saveAndFlush(
			new Customer("Ana López", "ana@example.com", "6441002000", "Av. Hidalgo 101", now)
		);
		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(ana, "408120001901", "MED-001", "DAC", true, now)
		);

		CustomerService customerService = new CustomerService(serviceAccountRepository);

		assertThat(customerService.buscarPorNumeroServicio(null)).isEmpty();
		assertThat(customerService.buscarPorNumeroServicio("")).isEmpty();
		assertThat(customerService.buscarPorNumeroServicio("   ")).isEmpty();
	}

	@Test
	void buscarPorNumeroServicioAplicaTrimOrdenaYMapeaSummary() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer ana = customerRepository.saveAndFlush(
			new Customer("Ana López", "ana@example.com", "6441002000", "Av. Hidalgo 101", now)
		);
		Customer carlos = customerRepository.saveAndFlush(
			new Customer("Carlos Ruiz", null, null, "Calle Morelos 202", now)
		);

		ServiceAccount secondByNumber = serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "408120004412", "MED-002", "01", false, now)
		);
		ServiceAccount firstByNumber = serviceAccountRepository.saveAndFlush(
			new ServiceAccount(ana, "408120001901", "MED-001", "DAC", true, now)
		);
		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "999000001111", "MED-003", "01", true, now)
		);

		CustomerService customerService = new CustomerService(serviceAccountRepository);

		List<ServiceAccountSummary> result = customerService.buscarPorNumeroServicio("  40812  ");

		assertThat(result).hasSize(2);
		assertThat(result.get(0)).isEqualTo(new ServiceAccountSummary(
			firstByNumber.getId(),
			ana.getId(),
			"Ana López",
			"Av. Hidalgo 101",
			"408120001901",
			"MED-001",
			"DAC",
			true
		));
		assertThat(result.get(1)).isEqualTo(new ServiceAccountSummary(
			secondByNumber.getId(),
			carlos.getId(),
			"Carlos Ruiz",
			"Calle Morelos 202",
			"408120004412",
			"MED-002",
			"01",
			false
		));
	}

	@Test
	void buscarPorNumeroServicioLimitaResultadosAQuince() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer customer = customerRepository.saveAndFlush(
			new Customer("Elena Vega", null, null, "Blvd. Kino 55", now)
		);

		for (int i = 18; i >= 1; i--) {
			serviceAccountRepository.save(
				new ServiceAccount(
					customer,
					String.format("50000%04d", i),
					"MED-500-" + i,
					"01",
					true,
					now
				)
			);
		}
		serviceAccountRepository.flush();

		CustomerService customerService = new CustomerService(serviceAccountRepository);

		List<ServiceAccountSummary> result = customerService.buscarPorNumeroServicio("50000");

		assertThat(result).hasSize(15);
		assertThat(result.getFirst().serviceNumber()).isEqualTo("500000001");
		assertThat(result.getLast().serviceNumber()).isEqualTo("500000015");
	}

	@Test
	void listarCuentasPorClienteRetornaListaVaciaCuandoCustomerIdEsNullOSinCuentas() {
		Instant now = Instant.parse("2026-11-26T12:00:00Z");
		Customer conCuenta = customerRepository.saveAndFlush(
			new Customer("Ana López", "ana@example.com", "6441002000", "Av. Hidalgo 101", now)
		);
		serviceAccountRepository.saveAndFlush(
			new ServiceAccount(conCuenta, "408120001901", "MED-001", "DAC", true, now)
		);
		Customer sinCuentas = customerRepository.saveAndFlush(
			new Customer("Luis Pérez", null, null, "Calle Juárez 88", now)
		);

		CustomerService customerService = new CustomerService(serviceAccountRepository);

		assertThat(customerService.listarCuentasPorCliente(null)).isEmpty();
		assertThat(customerService.listarCuentasPorCliente(sinCuentas.getId())).isEmpty();
		assertThat(customerService.listarCuentasPorCliente(UUID.randomUUID())).isEmpty();
	}

	@Test
	void listarCuentasPorClienteRetornaSoloCuentasDelClienteMapeadasASummary() {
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
		ServiceAccount carlosActiva = serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "408120004412", "MED-002", "01", true, now)
		);
		ServiceAccount carlosInactiva = serviceAccountRepository.saveAndFlush(
			new ServiceAccount(carlos, "999000001111", "MED-003", "01", false, now)
		);

		CustomerService customerService = new CustomerService(serviceAccountRepository);

		List<ServiceAccountSummary> result = customerService.listarCuentasPorCliente(carlos.getId());

		assertThat(result).hasSize(2);
		assertThat(result).containsExactlyInAnyOrder(
			new ServiceAccountSummary(
				carlosActiva.getId(),
				carlos.getId(),
				"Carlos Ruiz",
				"Calle Morelos 202",
				"408120004412",
				"MED-002",
				"01",
				true
			),
			new ServiceAccountSummary(
				carlosInactiva.getId(),
				carlos.getId(),
				"Carlos Ruiz",
				"Calle Morelos 202",
				"999000001111",
				"MED-003",
				"01",
				false
			)
		);
	}

	@Test
	void listarCuentasPorClienteConCustomerIdNullRetornaVacioSinConsultarRepositorio() {
		ServiceAccountRepository repositoryMock = mock(ServiceAccountRepository.class);
		CustomerService customerService = new CustomerService(repositoryMock);

		assertThat(customerService.listarCuentasPorCliente(null)).isEmpty();

		verifyNoInteractions(repositoryMock);
	}
}
