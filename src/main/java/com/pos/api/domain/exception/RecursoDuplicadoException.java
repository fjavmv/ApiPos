package com.pos.api.domain.exception;

/**
 * Base para los recursos duplicados (nombres, documentos fiscales, SKU, etc.).
 * El manejador web la traduce a HTTP 409.
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String message) {
        super(message);
    }
}
