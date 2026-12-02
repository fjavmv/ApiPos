package com.pos.api.web.dto;

import java.util.UUID;

/**
 * Producto activo con stock en o por debajo del mínimo.
 */
public record ProductoStockBajoResponse(
        UUID productoId,
        String sku,
        String nombre,
        int stockActual,
        int stockMinimo,
        int faltante
) {
}
