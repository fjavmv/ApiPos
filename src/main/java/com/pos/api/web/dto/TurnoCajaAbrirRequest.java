package com.pos.api.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Cuerpo de entrada para abrir un turno de caja.
 */
public record TurnoCajaAbrirRequest(
        @NotNull(message = "El monto inicial es obligatorio.")
        @DecimalMin(value = "0.00", message = "El monto inicial no puede ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "El monto inicial admite hasta 8 enteros y 2 decimales.")
        BigDecimal montoInicial
) {
}
