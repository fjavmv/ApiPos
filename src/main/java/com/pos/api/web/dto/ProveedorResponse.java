package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un proveedor.
 */
public record ProveedorResponse(
        UUID proveedorId,
        String nombre,
        String documentoFiscal,
        String direccion,
        String telefono,
        String email,
        String contacto,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
