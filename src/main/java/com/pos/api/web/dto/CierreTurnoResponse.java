package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Representación de salida del reporte de cierre de un turno de caja.
 */
public record CierreTurnoResponse(
        UUID turnoCajaId,
        UUID usuarioAperturaId,
        String usuarioAperturaNombre,
        LocalDateTime fechaApertura,
        LocalDateTime fechaCierre,
        String estado,
        BigDecimal montoInicial,
        long cantidadVentas,
        BigDecimal totalVentas,
        BigDecimal totalEfectivo,
        BigDecimal efectivoEsperado,
        BigDecimal montoFinalSistema,
        BigDecimal montoFinalReal,
        BigDecimal diferencia,
        List<ResumenVentasPorMetodoPagoResponse> pagosPorMetodo
) {
}
