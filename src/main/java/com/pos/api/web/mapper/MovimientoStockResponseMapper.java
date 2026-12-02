package com.pos.api.web.mapper;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.web.dto.MovimientoStockResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida del Kardex.
 */
@Component
public class MovimientoStockResponseMapper {

    public MovimientoStockResponse toResponse(MovimientoStock domain) {
        if (domain == null) {
            return null;
        }
        return new MovimientoStockResponse(
                domain.getMovimientoId(),
                domain.getProductoId(),
                domain.getProductoNombre(),
                domain.getProductoSku(),
                domain.getTipo(),
                domain.getCantidad(),
                domain.getMotivo(),
                domain.getUsuarioId(),
                domain.getVentaId(),
                domain.getStockActualResultante(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
