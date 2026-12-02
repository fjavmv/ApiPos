package com.pos.api.web.mapper;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.web.dto.MovimientoStockCreateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada del Kardex: convierte el DTO en el modelo de dominio.
 */
@Component
public class MovimientoStockRequestMapper {

    /** Convierte el DTO de creación; el tipo se valida al construir el dominio. */
    public MovimientoStock toDomain(MovimientoStockCreateRequest request) {
        if (request == null) {
            return null;
        }
        MovimientoStock domain = new MovimientoStock();
        domain.setProductoId(request.productoId());
        domain.setTipo(TipoMovimientoStock.from(request.tipo()));
        domain.setCantidad(request.cantidad());
        domain.setMotivo(request.motivo());
        return domain;
    }
}
