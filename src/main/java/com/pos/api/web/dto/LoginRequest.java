package com.pos.api.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo de entrada del login.
 */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio.")
        String email,
        @NotBlank(message = "La contraseña es obligatoria.")
        String password
) {
}
