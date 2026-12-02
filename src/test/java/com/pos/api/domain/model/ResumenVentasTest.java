package com.pos.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas unitarias del resumen de ventas, sin Spring ni base de datos.
 */
class ResumenVentasTest {

    @Test
    @DisplayName("El ticket promedio divide el total entre las ventas con dos decimales")
    void deberiaCalcularTicketPromedio() {
        ResumenVentas resumen = new ResumenVentas(3, new BigDecimal("300.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100.00"));

        assertEquals(new BigDecimal("33.33"), resumen.ticketPromedio());
    }

    @Test
    @DisplayName("Sin ventas el ticket promedio es cero")
    void deberiaDevolverCeroSinVentas() {
        ResumenVentas resumen = new ResumenVentas(0, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("0.00"));

        assertEquals(new BigDecimal("0.00"), resumen.ticketPromedio());
    }
}
