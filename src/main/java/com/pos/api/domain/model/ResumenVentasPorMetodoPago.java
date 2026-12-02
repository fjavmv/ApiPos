package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Total cobrado con un método de pago dentro de un rango de fechas.
 */
public record ResumenVentasPorMetodoPago(
        UUID metodoPagoId,
        String metodoPago,
        long cantidadPagos,
        BigDecimal total
) {
}
