package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un cliente.
 */
public record ClienteResponse(
        UUID clienteId,
        String documento,
        String nombre,
        String direccion,
        String telefono,
        String email,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
