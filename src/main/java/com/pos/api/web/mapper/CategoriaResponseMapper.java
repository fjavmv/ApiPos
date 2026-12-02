package com.pos.api.web.mapper;

import com.pos.api.domain.model.Categoria;
import com.pos.api.web.dto.CategoriaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de categorías.
 */
@Component
public class CategoriaResponseMapper {

    public CategoriaResponse toResponse(Categoria domain) {
        if (domain == null) {
            return null;
        }
        return new CategoriaResponse(
                domain.getCategoriaId(),
                domain.getNombre(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
