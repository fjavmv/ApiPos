package com.pos.api.web.mapper;

import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.ProveedorResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de proveedores.
 */
@Component
public class ProveedorResponseMapper {

    public ProveedorResponse toResponse(Proveedor domain) {
        if (domain == null) {
            return null;
        }
        return new ProveedorResponse(
                domain.getProveedorId(),
                domain.getNombre(),
                domain.getDocumentoFiscal(),
                domain.getDireccion(),
                domain.getTelefono(),
                domain.getEmail(),
                domain.getContacto(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
