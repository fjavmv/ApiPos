package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Resumen de una venta para los listados, sin detalle ni pagos.
 */
public record VentaResumenResponse(
        UUID ventaId,
        String numeroTicket,
        UUID clienteId,
        String clienteNombre,
        String clienteDocumento,
        UUID usuarioId,
        String usuarioNombre,
        UUID turnoCajaId,
        LocalDateTime fechaVenta,
        BigDecimal subtotal,
        BigDecimal totalImpuestos,
        BigDecimal totalDescuentos,
        BigDecimal total,
        String estado,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
