package com.pslsync.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pslsync.talleres.PslsyncApplication;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(CustomerController.class)
@ContextConfiguration(classes = PslsyncApplication.class)
class CustomerControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private CustomerService customerService;

	@Test
	void buscarClientesDevuelve200ConResumenDeCuentasYSerializaUuid() throws Exception {
		UUID serviceAccountId = UUID.randomUUID();
		UUID customerId = UUID.randomUUID();
		ServiceAccountSummary summary = new ServiceAccountSummary(
			serviceAccountId,
			customerId,
			"Ana López",
			"Av. Hidalgo 101",
			"408120001901",
			"MED-001",
			"DAC",
			true
		);
		when(customerService.buscarPorNumeroServicio("40812")).thenReturn(List.of(summary));

		MvcResult result = mockMvc.perform(get("/api/customers/search").param("q", "40812"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].serviceAccountId").value(serviceAccountId.toString()))
			.andExpect(jsonPath("$[0].customerId").value(customerId.toString()))
			.andExpect(jsonPath("$[0].customerFullName").value("Ana López"))
			.andExpect(jsonPath("$[0].serviceNumber").value("408120001901"))
			.andExpect(jsonPath("$[0].meterNumber").value("MED-001"))
			.andExpect(jsonPath("$[0].tariffCode").value("DAC"))
			.andExpect(jsonPath("$[0].active").value(true))
			.andReturn();

		ServiceAccountSummary[] deserialized = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			ServiceAccountSummary[].class
		);
		assertThat(deserialized).hasSize(1);
		assertThat(deserialized[0].serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(deserialized[0].customerId()).isEqualTo(customerId);
		verify(customerService).buscarPorNumeroServicio("40812");
	}

	@Test
	void listarCuentasPorClienteDevuelve200ConResumenDeCuentasYSerializaUuid() throws Exception {
		UUID customerId = UUID.randomUUID();
		UUID accountId1 = UUID.randomUUID();
		UUID accountId2 = UUID.randomUUID();
		ServiceAccountSummary cuentaActiva = new ServiceAccountSummary(
			accountId1,
			customerId,
			"Carlos Ruiz",
			"Calle Morelos 202",
			"408120004412",
			"MED-002",
			"01",
			true
		);
		ServiceAccountSummary cuentaInactiva = new ServiceAccountSummary(
			accountId2,
			customerId,
			"Carlos Ruiz",
			"Calle Morelos 202",
			"999000001111",
			"MED-003",
			"DAC",
			false
		);
		when(customerService.listarCuentasPorCliente(customerId))
			.thenReturn(List.of(cuentaActiva, cuentaInactiva));

		MvcResult result = mockMvc.perform(get("/api/customers/{customerId}/accounts", customerId))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].serviceAccountId").value(accountId1.toString()))
			.andExpect(jsonPath("$[0].customerId").value(customerId.toString()))
			.andExpect(jsonPath("$[0].customerFullName").value("Carlos Ruiz"))
			.andExpect(jsonPath("$[0].address").value("Calle Morelos 202"))
			.andExpect(jsonPath("$[0].serviceNumber").value("408120004412"))
			.andExpect(jsonPath("$[0].meterNumber").value("MED-002"))
			.andExpect(jsonPath("$[0].tariffCode").value("01"))
			.andExpect(jsonPath("$[0].active").value(true))
			.andExpect(jsonPath("$[1].serviceAccountId").value(accountId2.toString()))
			.andExpect(jsonPath("$[1].customerId").value(customerId.toString()))
			.andExpect(jsonPath("$[1].customerFullName").value("Carlos Ruiz"))
			.andExpect(jsonPath("$[1].address").value("Calle Morelos 202"))
			.andExpect(jsonPath("$[1].serviceNumber").value("999000001111"))
			.andExpect(jsonPath("$[1].meterNumber").value("MED-003"))
			.andExpect(jsonPath("$[1].tariffCode").value("DAC"))
			.andExpect(jsonPath("$[1].active").value(false))
			.andReturn();

		ServiceAccountSummary[] deserialized = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			ServiceAccountSummary[].class
		);
		assertThat(deserialized).hasSize(2);
		assertThat(deserialized[0].serviceAccountId()).isEqualTo(accountId1);
		assertThat(deserialized[0].customerId()).isEqualTo(customerId);
		assertThat(deserialized[1].serviceAccountId()).isEqualTo(accountId2);
		assertThat(deserialized[1].customerId()).isEqualTo(customerId);
		verify(customerService).listarCuentasPorCliente(customerId);
	}

	@Test
	void listarCuentasPorClienteSinCuentasDevuelve200ConListaVacia() throws Exception {
		UUID customerId = UUID.randomUUID();
		when(customerService.listarCuentasPorCliente(customerId)).thenReturn(List.of());

		mockMvc.perform(get("/api/customers/{customerId}/accounts", customerId))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$").isEmpty());

		verify(customerService).listarCuentasPorCliente(customerId);
	}

	@Test
	void listarCuentasPorClienteConUuidInvalidoDevuelve400() throws Exception {
		mockMvc.perform(get("/api/customers/{customerId}/accounts", "no-es-uuid"))
			.andExpect(status().isBadRequest());

		verifyNoInteractions(customerService);
	}
}
