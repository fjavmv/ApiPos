package com.pos.api.web.mapper;

import com.pos.api.domain.model.Rol;
import com.pos.api.web.dto.RolResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de roles.
 */
@Component
public class RolResponseMapper {

    public RolResponse toResponse(Rol domain) {
        if (domain == null) {
            return null;
        }
        return new RolResponse(
                domain.getRolId(),
                domain.getNombre(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
