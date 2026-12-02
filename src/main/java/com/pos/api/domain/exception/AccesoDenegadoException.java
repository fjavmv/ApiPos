package com.pos.api.domain.exception;

/**
 * Se lanza cuando el usuario autenticado no puede realizar una operación sobre un recurso ajeno.
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
