package com.pos.api.web.dto;

import java.util.UUID;

/**
 * Representación de un método de pago.
 */
public record MetodoPagoResponse(
        UUID metodoPagoId,
        String nombre
) {
}
