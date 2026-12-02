package com.pos.api.web.mapper;

import com.pos.api.domain.model.Marca;
import com.pos.api.web.dto.MarcaCreateRequest;
import com.pos.api.web.dto.MarcaUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de marcas: convierte los DTOs en el modelo de dominio.
 */
@Component
public class MarcaRequestMapper {

    /** Convierte el DTO de creación; el estado activo lo fija el caso de uso. */
    public Marca toDomain(MarcaCreateRequest request) {
        if (request == null) {
            return null;
        }
        Marca domain = new Marca();
        domain.setNombre(request.nombre());
        return domain;
    }

    /** Convierte el DTO de actualización; {@code estaActivo} puede venir nulo. */
    public Marca toDomain(MarcaUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Marca domain = new Marca();
        domain.setNombre(request.nombre());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }
}
