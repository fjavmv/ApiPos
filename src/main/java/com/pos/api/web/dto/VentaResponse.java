package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Representación completa de una venta con su detalle y sus pagos.
 */
public record VentaResponse(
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
        List<DetalleVentaResponse> detalles,
        List<PagoResponse> pagos,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
