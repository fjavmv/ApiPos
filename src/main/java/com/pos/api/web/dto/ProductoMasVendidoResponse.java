package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Unidades e importe vendidos de un producto.
 */
public record ProductoMasVendidoResponse(
        UUID productoId,
        String sku,
        String nombre,
        long cantidadVendida,
        BigDecimal totalVendido
) {
}
