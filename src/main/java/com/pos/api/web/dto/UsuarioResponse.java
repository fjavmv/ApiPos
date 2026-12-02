package com.pos.api.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un usuario.
 * Nunca incluye la contraseña ni su hash.
 */
public record UsuarioResponse(
        UUID usuarioId,
        String nombre,
        String email,
        UUID rolId,
        String rolNombre,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
