package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de una categoría.
 */
public record CategoriaResponse(
        UUID categoriaId,
        String nombre,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
