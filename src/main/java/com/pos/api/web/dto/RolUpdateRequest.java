package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para actualizar un rol.
 * {@code estaActivo} es opcional; si se omite, conserva el estado actual.
 */
public record RolUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50)
        String nombre,
        Boolean estaActivo
) {
}
