package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Resumen de un turno de caja con sus ventas, pagos y arqueo.
 *
 * @param efectivoEsperado monto inicial más el efectivo cobrado en el turno
 */
public record CierreTurno(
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
        List<ResumenVentasPorMetodoPago> pagosPorMetodo
) {
}
