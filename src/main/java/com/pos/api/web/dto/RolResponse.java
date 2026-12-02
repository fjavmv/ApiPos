package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un rol.
 */
public record RolResponse(
        UUID rolId,
        String nombre,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
