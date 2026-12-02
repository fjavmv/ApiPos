package com.pos.api.web.mapper;

import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.Usuario;
import com.pos.api.web.dto.UsuarioCreateRequest;
import com.pos.api.web.dto.UsuarioUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de usuarios.
 * Solo transporta el id del rol; el caso de uso resuelve y valida el rol completo.
 */
@Component
public class UsuarioRequestMapper {

    public Usuario toDomain(UsuarioCreateRequest request) {
        if (request == null) {
            return null;
        }
        Usuario domain = new Usuario();
        domain.setNombre(request.nombre());
        domain.setEmail(request.email());
        domain.setRol(rolConId(request.rolId()));
        return domain;
    }

    public Usuario toDomain(UsuarioUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Usuario domain = new Usuario();
        domain.setNombre(request.nombre());
        domain.setEmail(request.email());
        domain.setRol(rolConId(request.rolId()));
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }

    private Rol rolConId(java.util.UUID rolId) {
        if (rolId == null) {
            return null;
        }
        Rol rol = new Rol();
        rol.setRolId(rolId);
        return rol;
    }
}
