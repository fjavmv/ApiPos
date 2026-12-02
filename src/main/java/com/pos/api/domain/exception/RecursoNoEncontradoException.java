package com.pos.api.domain.exception;

/**
 * Base para los recursos solicitados que no existen.
 * El manejador web la traduce a HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
