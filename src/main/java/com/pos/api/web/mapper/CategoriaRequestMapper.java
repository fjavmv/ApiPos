package com.pos.api.web.mapper;

import com.pos.api.domain.model.Categoria;
import com.pos.api.web.dto.CategoriaCreateRequest;
import com.pos.api.web.dto.CategoriaUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de categorías: convierte los DTOs en el modelo de dominio.
 */
@Component
public class CategoriaRequestMapper {

    /** Convierte el DTO de creación; el estado activo lo fija el caso de uso. */
    public Categoria toDomain(CategoriaCreateRequest request) {
        if (request == null) {
            return null;
        }
        Categoria domain = new Categoria();
        domain.setNombre(request.nombre());
        return domain;
    }

    /** Convierte el DTO de actualización; {@code estaActivo} puede venir nulo. */
    public Categoria toDomain(CategoriaUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Categoria domain = new Categoria();
        domain.setNombre(request.nombre());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }
}
