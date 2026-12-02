package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Unidades vendidas e importe acumulado de un producto en un rango de fechas.
 */
public record ProductoMasVendido(
        UUID productoId,
        String sku,
        String nombre,
        long cantidadVendida,
        BigDecimal totalVendido
) {
}
