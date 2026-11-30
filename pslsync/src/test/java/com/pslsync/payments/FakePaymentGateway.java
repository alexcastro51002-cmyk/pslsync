package com.pslsync.payments;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class FakePaymentGateway implements PaymentGateway {

	record CargoRegistrado(UUID billId, String cardLast4, String cardBrand, BigDecimal amount) {
	}

	private final List<CargoRegistrado> cargos = new ArrayList<>();

	@Override
	public String autorizarCargo(UUID billId, String cardLast4, String cardBrand, BigDecimal amount) {
		cargos.add(new CargoRegistrado(billId, cardLast4, cardBrand, amount));
		return "AUTH-FAKE-" + cargos.size();
	}

	List<CargoRegistrado> getCargos() {
		return List.copyOf(cargos);
	}
}
