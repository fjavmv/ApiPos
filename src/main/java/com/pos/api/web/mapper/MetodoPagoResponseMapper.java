package com.pos.api.web.mapper;

import com.pos.api.domain.model.MetodoPago;
import com.pos.api.web.dto.MetodoPagoResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de métodos de pago.
 */
@Component
public class MetodoPagoResponseMapper {

    public MetodoPagoResponse toResponse(MetodoPago domain) {
        if (domain == null) {
            return null;
        }
        return new MetodoPagoResponse(domain.getMetodoPagoId(), domain.getNombre());
    }
}
