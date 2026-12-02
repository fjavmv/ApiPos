package com.pos.api.web.mapper;

import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.ProveedorCreateRequest;
import com.pos.api.web.dto.ProveedorUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de proveedores: convierte los DTOs en el modelo de dominio.
 */
@Component
public class ProveedorRequestMapper {

    /** Convierte el DTO de creación; el estado activo lo fija el caso de uso. */
    public Proveedor toDomain(ProveedorCreateRequest request) {
        if (request == null) {
            return null;
        }
        Proveedor domain = new Proveedor();
        domain.setNombre(request.nombre());
        domain.setDocumentoFiscal(request.documentoFiscal());
        domain.setDireccion(request.direccion());
        domain.setTelefono(request.telefono());
        domain.setEmail(request.email());
        domain.setContacto(request.contacto());
        return domain;
    }

    /** Convierte el DTO de actualización; {@code estaActivo} puede venir nulo. */
    public Proveedor toDomain(ProveedorUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Proveedor domain = new Proveedor();
        domain.setNombre(request.nombre());
        domain.setDocumentoFiscal(request.documentoFiscal());
        domain.setDireccion(request.direccion());
        domain.setTelefono(request.telefono());
        domain.setEmail(request.email());
        domain.setContacto(request.contacto());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }
}
