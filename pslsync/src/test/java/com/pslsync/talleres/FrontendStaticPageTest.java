package com.pslsync.talleres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class FrontendStaticPageTest {

	private static final Pattern SRC_OR_HREF_EXTERNAL_URL = Pattern.compile(
		"(?:src|href)\\s*=\\s*[\"']https?://",
		Pattern.CASE_INSENSITIVE
	);

	private static final Pattern BUILD_PAYMENT_PAYLOAD_BLOCK = Pattern.compile(
		"function\\s+buildPaymentPayload\\b[\\s\\S]*?\\n\\s*\\}"
	);

	@Autowired
	private MockMvc mockMvc;

	@Test
	void paginaPrincipalSeSirveEnRaizYEnIndexHtml() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(forwardedUrl("index.html"));

		MvcResult indexResult = mockMvc.perform(get("/index.html"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
			.andReturn();

		String html = indexResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
		assertThat(html).contains(
			"id=\"serviceNumberInput\"",
			"/api/customers/search",
			"/api/billing/accounts/",
			"/api/payments",
			"Esta factura ya fue pagada"
		);
	}

	@Test
	void paginaPrincipalSinCdnExternosYContratoDeNueveCamposSinPanNiCvv() throws Exception {
		MvcResult indexResult = mockMvc.perform(get("/index.html"))
			.andExpect(status().isOk())
			.andReturn();

		String html = indexResult.getResponse().getContentAsString(StandardCharsets.UTF_8);

		assertThat(SRC_OR_HREF_EXTERNAL_URL.matcher(html).find()).isFalse();
		assertThat(html).doesNotContain("https://", "http://");

		assertThat(html).contains(
			"billId",
			"serviceAccountId",
			"amountPaid",
			"cardLast4",
			"cardBrand",
			"customerName",
			"serviceNumber",
			"billingPeriod",
			"consumedKwh",
			"receiptFolio",
			"authorizationCode",
			"issuedAt",
			"previousReadingKwh",
			"currentReadingKwh",
			"tariffRate",
			"amountDue",
			"dueDate"
		);

		Matcher payloadFnMatcher = BUILD_PAYMENT_PAYLOAD_BLOCK.matcher(html);
		assertThat(payloadFnMatcher.find()).isTrue();
		String payloadFn = payloadFnMatcher.group();
		assertThat(payloadFn.toLowerCase()).doesNotContain("cvv", "pan", "cardnumber");
	}
}
