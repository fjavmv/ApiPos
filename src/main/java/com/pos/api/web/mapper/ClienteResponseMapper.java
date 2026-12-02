package com.pos.api.web.mapper;

import com.pos.api.domain.model.Cliente;
import com.pos.api.web.dto.ClienteResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de clientes.
 */
@Component
public class ClienteResponseMapper {

    public ClienteResponse toResponse(Cliente domain) {
        if (domain == null) {
            return null;
        }
        return new ClienteResponse(
                domain.getClienteId(),
                domain.getDocumento(),
                domain.getNombre(),
                domain.getDireccion(),
                domain.getTelefono(),
                domain.getEmail(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
