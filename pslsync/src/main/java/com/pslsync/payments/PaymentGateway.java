package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGateway {

	String autorizarCargo(UUID billId, String cardLast4, String cardBrand, BigDecimal amount);
}
