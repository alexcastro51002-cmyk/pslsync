package com.pslsync.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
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

@WebMvcTest(ConsumptionBillController.class)
@ContextConfiguration(classes = PslsyncApplication.class)
class ConsumptionBillControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private ConsumptionBillService consumptionBillService;

	@Test
	void consultarConsumoDevuelve200ConResumenYSerializaUuidYBigDecimal() throws Exception {
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		ConsumptionBillSummary summary = new ConsumptionBillSummary(
			billId,
			serviceAccountId,
			"2026-10",
			LocalDate.of(2026, 9, 1),
			LocalDate.of(2026, 10, 31),
			new BigDecimal("1420.00"),
			new BigDecimal("1685.00"),
			new BigDecimal("265.00"),
			new BigDecimal("2.6000"),
			new BigDecimal("689.00"),
			LocalDate.of(2026, 11, 30),
			BillStatus.PENDING
		);
		when(consumptionBillService.consultarConsumoActual(serviceAccountId)).thenReturn(Optional.of(summary));

		MvcResult result = mockMvc.perform(get("/api/billing/accounts/{serviceAccountId}/consumption", serviceAccountId))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.billId").value(billId.toString()))
			.andExpect(jsonPath("$.serviceAccountId").value(serviceAccountId.toString()))
			.andExpect(jsonPath("$.billingPeriod").value("2026-10"))
			.andExpect(jsonPath("$.consumedKwh").value(265.00))
			.andExpect(jsonPath("$.amountDue").value(689.00))
			.andExpect(jsonPath("$.status").value("PENDING"))
			.andReturn();

		ConsumptionBillSummary deserialized = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			ConsumptionBillSummary.class
		);
		assertThat(deserialized.billId()).isEqualTo(billId);
		assertThat(deserialized.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(deserialized.consumedKwh()).isEqualByComparingTo("265.00");
		assertThat(deserialized.tariffRate()).isEqualByComparingTo("2.6000");
		assertThat(deserialized.amountDue()).isEqualByComparingTo("689.00");
		verify(consumptionBillService).consultarConsumoActual(serviceAccountId);
	}

	@Test
	void consultarConsumoDevuelve404CuandoNoExisteFactura() throws Exception {
		UUID serviceAccountId = UUID.randomUUID();
		when(consumptionBillService.consultarConsumoActual(serviceAccountId)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/billing/accounts/{serviceAccountId}/consumption", serviceAccountId))
			.andExpect(status().isNotFound());

		verify(consumptionBillService).consultarConsumoActual(serviceAccountId);
	}
}
