package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementación simulada de {@link PaymentGateway} que autoriza cargos en memoria y deja traza en el registro de la
 * aplicación con el número de tarjeta enmascarado ({@code **** **** **** <cardLast4>}).
 */
@Component
public class LoggingPaymentGateway implements PaymentGateway {

	private static final Logger log = LoggerFactory.getLogger(LoggingPaymentGateway.class);

	/**
	 * Simula la autorización de un cargo generando un código con prefijo {@code AUTH-} seguido de 12 caracteres
	 * hexadecimales en mayúsculas obtenidos de un {@link UUID} aleatorio, y registra la operación en log con la
	 * tarjeta enmascarada.
	 *
	 * @param billId identificador único de la factura a cobrar
	 * @param cardLast4 últimos 4 dígitos de la tarjeta utilizada para construir la máscara en log
	 * @param cardBrand marca comercial de la tarjeta
	 * @param amount importe del cargo autorizado
	 * @return código de autorización simulado con formato {@code AUTH-<12 caracteres hexadecimales>}
	 */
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
