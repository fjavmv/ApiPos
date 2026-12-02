package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para crear un rol.
 */
public record RolCreateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50)
        String nombre
) {
}
