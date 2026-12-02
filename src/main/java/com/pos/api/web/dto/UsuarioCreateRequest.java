package com.pos.api.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Cuerpo de entrada para crear un usuario.
 * La contraseña se recibe en texto plano y se hashea antes de persistir.
 */
public record UsuarioCreateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre,
        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no es válido.")
        @Size(max = 100)
        String email,
        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        String password,
        @NotNull(message = "El rol es obligatorio.")
        UUID rolId
) {
}
