package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de una marca.
 */
public record MarcaResponse(
        UUID marcaId,
        String nombre,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
