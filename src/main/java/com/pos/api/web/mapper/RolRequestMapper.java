package com.pos.api.web.mapper;

import com.pos.api.domain.model.Rol;
import com.pos.api.web.dto.RolCreateRequest;
import com.pos.api.web.dto.RolUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de roles.
 */
@Component
public class RolRequestMapper {

    public Rol toDomain(RolCreateRequest request) {
        if (request == null) {
            return null;
        }
        Rol domain = new Rol();
        domain.setNombre(request.nombre());
        return domain;
    }

    public Rol toDomain(RolUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Rol domain = new Rol();
        domain.setNombre(request.nombre());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }
}
