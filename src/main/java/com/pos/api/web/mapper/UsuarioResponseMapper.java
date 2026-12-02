package com.pos.api.web.mapper;

import com.pos.api.domain.model.Usuario;
import com.pos.api.web.dto.UsuarioResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de usuarios.
 */
@Component
public class UsuarioResponseMapper {

    public UsuarioResponse toResponse(Usuario domain) {
        if (domain == null) {
            return null;
        }
        return new UsuarioResponse(
                domain.getUsuarioId(),
                domain.getNombre(),
                domain.getEmail(),
                domain.getRol() == null ? null : domain.getRol().getRolId(),
                domain.getRol() == null ? null : domain.getRol().getNombre(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
