package com.pslsync.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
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
}
