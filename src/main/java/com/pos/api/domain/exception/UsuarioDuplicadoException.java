package com.pos.api.domain.exception;

/**
 * Se lanza cuando el email de un usuario ya está registrado.
 */
public class UsuarioDuplicadoException extends RecursoDuplicadoException {

    public UsuarioDuplicadoException(String email) {
        super("Ya existe un usuario con el email: " + email);
    }
}
