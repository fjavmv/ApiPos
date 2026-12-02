package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Monto y cantidad de pagos agrupados por método.
 */
public record ResumenVentasPorMetodoPagoResponse(
        UUID metodoPagoId,
        String metodoPago,
        long cantidadPagos,
        BigDecimal total
) {
}
