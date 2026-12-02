package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un turno de caja.
 */
public record TurnoCajaResponse(
        UUID turnoCajaId,
        UUID usuarioAperturaId,
        String usuarioAperturaNombre,
        LocalDateTime fechaApertura,
        BigDecimal montoInicial,
        LocalDateTime fechaCierre,
        BigDecimal montoFinalSistema,
        BigDecimal montoFinalReal,
        BigDecimal diferencia,
        String estado,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
