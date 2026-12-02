package com.pos.api.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de entrada para actualizar un proveedor.
 * {@code estaActivo} es opcional; si se omite, conserva el estado actual.
 */
public record ProveedorUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150)
        String nombre,
        @Size(max = 50)
        String documentoFiscal,
        @Size(max = 255)
        String direccion,
        @Size(max = 30)
        String telefono,
        @Email(message = "El email no es válido.")
        @Size(max = 150)
        String email,
        @Size(max = 150)
        String contacto,
        Boolean estaActivo
) {
}
