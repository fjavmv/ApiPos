package com.pos.api.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Cuerpo de entrada para registrar un movimiento de inventario.
 * {@code tipo} acepta ENTRADA, SALIDA o AJUSTE sin distinguir mayúsculas.
 */
public record MovimientoStockCreateRequest(
        @NotNull(message = "El producto es obligatorio.")
        UUID productoId,
        @NotBlank(message = "El tipo es obligatorio.")
        @Size(max = 20)
        String tipo,
        @NotNull(message = "La cantidad es obligatoria.")
        @Min(value = 0, message = "La cantidad no puede ser negativa.")
        Integer cantidad,
        @NotBlank(message = "El motivo es obligatorio.")
        @Size(max = 255)
        String motivo
) {
}
