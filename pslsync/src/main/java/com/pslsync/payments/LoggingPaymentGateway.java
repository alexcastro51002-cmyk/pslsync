package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingPaymentGateway implements PaymentGateway {

	private static final Logger log = LoggerFactory.getLogger(LoggingPaymentGateway.class);

	@Override
	public String autorizarCargo(UUID billId, String cardLast4, String cardBrand, BigDecimal amount) {
		String maskedCard = "**** **** **** " + cardLast4;
		String authorizationCode = "AUTH-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
		log.info(
			"Cargo simulado autorizado: billId={}, tarjeta={}, marca={}, monto={}, authCode={}",
			billId,
			maskedCard,
			cardBrand,
			amount,
			authorizationCode
		);
		return authorizationCode;
	}
}
