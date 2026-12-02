package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para actualizar una categoría.
 * {@code estaActivo} es opcional; si se omite, conserva el estado actual.
 */
public record CategoriaUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre,
        Boolean estaActivo
) {
}
