package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Totales de ventas completadas agrupados por día.
 */
public record VentaPorDia(
        LocalDate fecha,
        long cantidadVentas,
        BigDecimal total
) {
}
