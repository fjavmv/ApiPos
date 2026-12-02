package com.pos.api.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para actualizar un cliente.
 * {@code estaActivo} es opcional; si se omite, conserva el estado actual.
 */
public record ClienteUpdateRequest(
        @NotBlank(message = "El documento es obligatorio.")
        @Size(max = 50)
        String documento,
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150)
        String nombre,
        @Size(max = 255)
        String direccion,
        @Size(max = 50)
        String telefono,
        @Email(message = "El email no es válido.")
        @Size(max = 100)
        String email,
        Boolean estaActivo
) {
}
