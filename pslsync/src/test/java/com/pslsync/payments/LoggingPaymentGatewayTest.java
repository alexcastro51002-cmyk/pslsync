package com.pslsync.payments;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class LoggingPaymentGatewayTest {

	private Logger logger;
	private Level previousLevel;
	private ListAppender<ILoggingEvent> listAppender;
	private LoggingPaymentGateway gateway;

	@BeforeEach
	void setUp() {
		logger = (Logger) LoggerFactory.getLogger(LoggingPaymentGateway.class);
		previousLevel = logger.getLevel();
		logger.setLevel(Level.INFO);

		listAppender = new ListAppender<>();
		listAppender.start();
		logger.addAppender(listAppender);

		gateway = new LoggingPaymentGateway();
	}

	@AfterEach
	void tearDown() {
		logger.detachAppender(listAppender);
		listAppender.stop();
		logger.setLevel(previousLevel);
	}

	@Test
	void autorizarCargoGeneraCodigoAuthYRegistraLogConTarjetaEnmascaradaSinPanNiCvv() {
		UUID billId = UUID.fromString("11111111-2222-3333-4444-555555555555");
		BigDecimal amount = new BigDecimal("689.00");

		String authCode = gateway.autorizarCargo(billId, "4242", "VISA", amount);

		assertThat(authCode).matches("^AUTH-[0-9A-F]{12}$");
		assertThat(listAppender.list).hasSize(1);

		ILoggingEvent event = listAppender.list.getFirst();
		assertThat(event.getLevel()).isEqualTo(Level.INFO);
		assertThat(event.getFormattedMessage())
			.contains("billId=" + billId)
			.contains("tarjeta=**** **** **** 4242")
			.contains("marca=VISA")
			.contains("monto=689.00")
			.contains("authCode=" + authCode)
			.doesNotContainIgnoringCase("pan")
			.doesNotContainIgnoringCase("cvv")
			.doesNotContainPattern("\\b\\d{13,19}\\b");
	}

	@Test
	void autorizarCargoGeneraCodigosUnicosEnInvocacionesConsecutivas() {
		UUID billId = UUID.fromString("11111111-2222-3333-4444-555555555555");

		String firstAuthCode = gateway.autorizarCargo(billId, "4242", "VISA", new BigDecimal("689.00"));
		String secondAuthCode = gateway.autorizarCargo(billId, "1111", "MASTERCARD", new BigDecimal("540.50"));

		assertThat(firstAuthCode).matches("^AUTH-[0-9A-F]{12}$");
		assertThat(secondAuthCode).matches("^AUTH-[0-9A-F]{12}$").isNotEqualTo(firstAuthCode);
		assertThat(listAppender.list).hasSize(2);
		assertThat(listAppender.list.get(0).getFormattedMessage()).contains("**** **** **** 4242");
		assertThat(listAppender.list.get(1).getFormattedMessage()).contains("**** **** **** 1111");
	}
}
