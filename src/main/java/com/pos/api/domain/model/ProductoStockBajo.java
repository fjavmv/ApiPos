package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Producto activo cuyo stock actual está en o por debajo del mínimo configurado.
 *
 * @param faltante unidades necesarias para alcanzar el stock mínimo
 */
public record ProductoStockBajo(
        UUID productoId,
        String sku,
        String nombre,
        int stockActual,
        int stockMinimo,
        int faltante
) {
}
