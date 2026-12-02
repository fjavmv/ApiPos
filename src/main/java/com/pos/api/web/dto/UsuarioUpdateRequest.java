package com.pos.api.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Cuerpo de entrada para actualizar un usuario.
 * {@code password} y {@code estaActivo} son opcionales; si se omiten, conservan su valor.
 */
public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre,
        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no es válido.")
        @Size(max = 100)
        String email,
        @NotNull(message = "El rol es obligatorio.")
        UUID rolId,
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        String password,
        Boolean estaActivo
) {
}
