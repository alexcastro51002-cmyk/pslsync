package com.pslsync.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pslsync.talleres.PslsyncApplication;
import java.math.BigDecimal;
import java.time.Instant;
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

@WebMvcTest(PaymentController.class)
@ContextConfiguration(classes = PslsyncApplication.class)
class PaymentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private PaymentService paymentService;

	@Test
	void crearPagoValidoDevuelve201YSerializaUuidBigDecimalEInstant() throws Exception {
		UUID receiptId = UUID.randomUUID();
		UUID paymentId = UUID.randomUUID();
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		Instant issuedAt = Instant.parse("2026-11-26T12:00:00Z");

		CreatePaymentRequest request = new CreatePaymentRequest(
			billId,
			serviceAccountId,
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);

		String requestJson = objectMapper.writeValueAsString(request);
		assertThat(requestJson).doesNotContain("cvv", "pan", "cardNumber");
		CreatePaymentRequest roundTripRequest = objectMapper.readValue(requestJson, CreatePaymentRequest.class);
		assertThat(roundTripRequest.billId()).isEqualTo(billId);
		assertThat(roundTripRequest.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(roundTripRequest.amountPaid()).isEqualByComparingTo("689.00");

		PaymentReceiptView receiptView = new PaymentReceiptView(
			receiptId,
			paymentId,
			billId,
			serviceAccountId,
			"REC-20261126-0001",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00"),
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"AUTH-123456",
			issuedAt
		);
		when(paymentService.registrarPago(eq(request))).thenReturn(receiptView);

		MvcResult result = mockMvc.perform(post("/api/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestJson))
			.andExpect(status().isCreated())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.receiptId").value(receiptId.toString()))
			.andExpect(jsonPath("$.billId").value(billId.toString()))
			.andExpect(jsonPath("$.receiptFolio").value("REC-20261126-0001"))
			.andExpect(jsonPath("$.cardLast4").value("4242"))
			.andExpect(jsonPath("$.issuedAt").value("2026-11-26T12:00:00Z"))
			.andReturn();

		PaymentReceiptView deserialized = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			PaymentReceiptView.class
		);
		assertThat(deserialized.receiptId()).isEqualTo(receiptId);
		assertThat(deserialized.paymentId()).isEqualTo(paymentId);
		assertThat(deserialized.billId()).isEqualTo(billId);
		assertThat(deserialized.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(deserialized.amountPaid()).isEqualByComparingTo("689.00");
		assertThat(deserialized.consumedKwh()).isEqualByComparingTo("265.00");
		assertThat(deserialized.issuedAt()).isEqualTo(issuedAt);
		verify(paymentService).registrarPago(eq(request));
	}

	@Test
	void crearPagoConCamposRequeridosFaltantesOEnBlancoDevuelve400() throws Exception {
		CreatePaymentRequest invalidRequest = new CreatePaymentRequest(
			null,
			null,
			new BigDecimal("689.00"),
			"   ",
			"",
			"",
			"",
			"",
			new BigDecimal("265.00")
		);

		mockMvc.perform(post("/api/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalidRequest)))
			.andExpect(status().isBadRequest());

		verifyNoInteractions(paymentService);
	}

	@Test
	void crearPagoConMontoCeroONegativoDevuelve400() throws Exception {
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();

		CreatePaymentRequest zeroAmountRequest = new CreatePaymentRequest(
			billId,
			serviceAccountId,
			BigDecimal.ZERO,
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);
		CreatePaymentRequest negativeAmountRequest = new CreatePaymentRequest(
			billId,
			serviceAccountId,
			new BigDecimal("-15.50"),
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);

		mockMvc.perform(post("/api/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(zeroAmountRequest)))
			.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(negativeAmountRequest)))
			.andExpect(status().isBadRequest());

		verifyNoInteractions(paymentService);
	}

	@Test
	void crearPagoDeFacturaYaPagadaDevuelve409Conflict() throws Exception {
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		CreatePaymentRequest request = new CreatePaymentRequest(
			billId,
			serviceAccountId,
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00")
		);
		when(paymentService.registrarPago(eq(request))).thenThrow(new FacturaYaPagadaException(billId));

		mockMvc.perform(post("/api/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isConflict());

		verify(paymentService).registrarPago(eq(request));
	}

	@Test
	void consultarReciboExistenteDevuelve200ConUuidBigDecimalEInstant() throws Exception {
		UUID receiptId = UUID.randomUUID();
		UUID paymentId = UUID.randomUUID();
		UUID billId = UUID.randomUUID();
		UUID serviceAccountId = UUID.randomUUID();
		Instant issuedAt = Instant.parse("2026-11-26T12:00:00Z");

		PaymentReceiptView receiptView = new PaymentReceiptView(
			receiptId,
			paymentId,
			billId,
			serviceAccountId,
			"REC-20261126-0001",
			"Ana López",
			"408120001901",
			"2026-10",
			new BigDecimal("265.00"),
			new BigDecimal("689.00"),
			"4242",
			"VISA",
			"AUTH-123456",
			issuedAt
		);
		when(paymentService.consultarReciboPorFolio("REC-20261126-0001")).thenReturn(Optional.of(receiptView));

		MvcResult result = mockMvc.perform(get("/api/payments/receipts/{receiptFolio}", "REC-20261126-0001"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.receiptId").value(receiptId.toString()))
			.andExpect(jsonPath("$.billId").value(billId.toString()))
			.andExpect(jsonPath("$.receiptFolio").value("REC-20261126-0001"))
			.andExpect(jsonPath("$.amountPaid").value(689.00))
			.andExpect(jsonPath("$.issuedAt").value("2026-11-26T12:00:00Z"))
			.andReturn();

		PaymentReceiptView deserialized = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			PaymentReceiptView.class
		);
		assertThat(deserialized.receiptId()).isEqualTo(receiptId);
		assertThat(deserialized.paymentId()).isEqualTo(paymentId);
		assertThat(deserialized.billId()).isEqualTo(billId);
		assertThat(deserialized.serviceAccountId()).isEqualTo(serviceAccountId);
		assertThat(deserialized.amountPaid()).isEqualByComparingTo("689.00");
		assertThat(deserialized.consumedKwh()).isEqualByComparingTo("265.00");
		assertThat(deserialized.issuedAt()).isEqualTo(issuedAt);
		verify(paymentService).consultarReciboPorFolio("REC-20261126-0001");
	}

	@Test
	void consultarReciboInexistenteDevuelve404() throws Exception {
		when(paymentService.consultarReciboPorFolio("REC-NO-EXISTE")).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/payments/receipts/{receiptFolio}", "REC-NO-EXISTE"))
			.andExpect(status().isNotFound());

		verify(paymentService).consultarReciboPorFolio("REC-NO-EXISTE");
	}
}
