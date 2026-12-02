package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para anular una venta.
 */
public record AnularVentaRequest(
        @NotBlank(message = "El motivo de anulación es obligatorio.")
        @Size(max = 255, message = "El motivo admite hasta 255 caracteres.")
        String motivo
) {
}
