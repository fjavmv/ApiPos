package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representación de salida de las ventas agrupadas por día.
 */
public record VentaPorDiaResponse(
        LocalDate fecha,
        long cantidadVentas,
        BigDecimal total
) {
}
