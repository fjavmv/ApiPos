package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.MetodoPago;
import com.pos.api.infrastructure.persistence.entity.MetodoPagoEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de métodos de pago.
 */
@Component
public class MetodoPagoMapper {

    public MetodoPago toDomain(MetodoPagoEntity entity) {
        if (entity == null) {
            return null;
        }
        MetodoPago domain = new MetodoPago();
        domain.setMetodoPagoId(entity.getMetodoPagoId());
        domain.setNombre(entity.getNombre());
        domain.setEstaActivo(entity.getEstaActivo());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }
}
