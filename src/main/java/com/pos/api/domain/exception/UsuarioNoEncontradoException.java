package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el usuario solicitado no existe.
 */
public class UsuarioNoEncontradoException extends RecursoNoEncontradoException {

    public UsuarioNoEncontradoException(UUID usuarioId) {
        super("No existe el usuario con el id: " + usuarioId);
    }

    public UsuarioNoEncontradoException(String email) {
        super("No existe el usuario con el email: " + email);
    }
}
