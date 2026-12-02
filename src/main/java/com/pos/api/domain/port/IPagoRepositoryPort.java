package com.pos.api.domain.port;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Puerto de salida del dominio para consultas agregadas sobre los pagos.
 */
public interface IPagoRepositoryPort {

    /** Suma los pagos en efectivo de las ventas completadas de un turno de caja. */
    BigDecimal sumarEfectivoPorTurno(UUID turnoCajaId);
}
