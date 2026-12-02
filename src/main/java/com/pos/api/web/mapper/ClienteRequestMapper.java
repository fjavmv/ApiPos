package com.pos.api.web.mapper;

import com.pos.api.domain.model.Cliente;
import com.pos.api.web.dto.ClienteCreateRequest;
import com.pos.api.web.dto.ClienteUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de clientes: convierte los DTOs en el modelo de dominio.
 */
@Component
public class ClienteRequestMapper {

    /** Convierte el DTO de creación; el estado activo lo fija el caso de uso. */
    public Cliente toDomain(ClienteCreateRequest request) {
        if (request == null) {
            return null;
        }
        Cliente domain = new Cliente();
        domain.setDocumento(request.documento());
        domain.setNombre(request.nombre());
        domain.setDireccion(request.direccion());
        domain.setTelefono(request.telefono());
        domain.setEmail(request.email());
        return domain;
    }

    /** Convierte el DTO de actualización; {@code estaActivo} puede venir nulo. */
    public Cliente toDomain(ClienteUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Cliente domain = new Cliente();
        domain.setDocumento(request.documento());
        domain.setNombre(request.nombre());
        domain.setDireccion(request.direccion());
        domain.setTelefono(request.telefono());
        domain.setEmail(request.email());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }
}
