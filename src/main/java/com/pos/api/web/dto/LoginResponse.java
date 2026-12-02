package com.pos.api.web.dto;

import java.util.UUID;

/**
 * Respuesta del login: token Bearer y datos básicos del usuario autenticado.
 */
public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        UUID usuarioId,
        String nombre,
        String email,
        String rol
) {
}
