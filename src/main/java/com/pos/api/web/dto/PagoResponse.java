package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pago aplicado a una venta.
 */
public record PagoResponse(
        UUID pagoId,
        UUID metodoPagoId,
        String metodoPagoNombre,
        BigDecimal monto,
        BigDecimal montoRecibido,
        BigDecimal cambioEntregado,
        String referencia
) {
}
