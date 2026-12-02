package com.pos.api.web.dto;

import com.pos.api.domain.model.TipoMovimientoStock;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un movimiento de inventario.
 * {@code stockActualResultante} solo se informa en la creación.
 */
public record MovimientoStockResponse(
        UUID movimientoId,
        UUID productoId,
        String productoNombre,
        String productoSku,
        TipoMovimientoStock tipo,
        Integer cantidad,
        String motivo,
        UUID usuarioId,
        UUID ventaId,
        Integer stockActualResultante,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
