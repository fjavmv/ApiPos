package com.pos.api.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Cuerpo de entrada para cerrar un turno de caja con el efectivo contado.
 */
public record TurnoCajaCerrarRequest(
        @NotNull(message = "El monto final real es obligatorio.")
        @DecimalMin(value = "0.00", message = "El monto final real no puede ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "El monto final real admite hasta 8 enteros y 2 decimales.")
        BigDecimal montoFinalReal
) {
}
