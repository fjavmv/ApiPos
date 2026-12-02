package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Totales de las ventas completadas en un rango de fechas.
 * El ticket promedio se calcula a partir del total y la cantidad de ventas.
 */
public record ResumenVentas(
        long cantidadVentas,
        BigDecimal subtotal,
        BigDecimal totalDescuentos,
        BigDecimal totalImpuestos,
        BigDecimal total
) {

    /** Promedio por venta con dos decimales; cero cuando no hay ventas. */
    public BigDecimal ticketPromedio() {
        if (cantidadVentas <= 0 || total == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.divide(BigDecimal.valueOf(cantidadVentas), 2, RoundingMode.HALF_UP);
    }
}
