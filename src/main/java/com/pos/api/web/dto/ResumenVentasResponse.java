package com.pos.api.web.dto;

import java.math.BigDecimal;

/**
 * Totales de ventas completadas en un rango de fechas.
 */
public record ResumenVentasResponse(
        long cantidadVentas,
        BigDecimal subtotal,
        BigDecimal totalDescuentos,
        BigDecimal totalImpuestos,
        BigDecimal total,
        BigDecimal ticketPromedio
) {
}
