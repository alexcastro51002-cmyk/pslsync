package com.pslsync.customers;

import java.util.UUID;

/**
 * Proyección inmutable de una cuenta de servicio eléctrico junto con los datos principales de su titular.
 * <p>
 * Se expone como resultado de las búsquedas incrementales por número de servicio sin exponer las entidades JPA.
 *
 * @param serviceAccountId identificador único de la cuenta de servicio
 * @param customerId identificador único del cliente titular
 * @param customerFullName nombre completo del cliente titular
 * @param address domicilio registrado del cliente titular
 * @param serviceNumber número de servicio único de la cuenta
 * @param meterNumber número de serie único del medidor eléctrico
 * @param tariffCode clave de la tarifa eléctrica asignada
 * @param active indica si la cuenta de servicio se encuentra activa
 */
public record ServiceAccountSummary(
	UUID serviceAccountId,
	UUID customerId,
	String customerFullName,
	String address,
	String serviceNumber,
	String meterNumber,
	String tariffCode,
	boolean active
) {
}
