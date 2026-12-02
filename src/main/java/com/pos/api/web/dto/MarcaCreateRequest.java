package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para crear una marca.
 * Al crear, la marca siempre queda activa.
 */
public record MarcaCreateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre
) {
}
