package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Línea de una venta con los precios históricos al momento de la transacción.
 */
public record DetalleVentaResponse(
        UUID detalleVentaId,
        UUID productoId,
        String productoNombre,
        String productoSku,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal descuentoItem,
        BigDecimal subtotal
) {
}
