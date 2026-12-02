package com.pos.api.web.mapper;

import com.pos.api.domain.model.Marca;
import com.pos.api.web.dto.MarcaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de marcas.
 */
@Component
public class MarcaResponseMapper {

    public MarcaResponse toResponse(Marca domain) {
        if (domain == null) {
            return null;
        }
        return new MarcaResponse(
                domain.getMarcaId(),
                domain.getNombre(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
