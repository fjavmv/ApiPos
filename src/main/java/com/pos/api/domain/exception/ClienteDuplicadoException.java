package com.pos.api.domain.exception;

/**
 * Se lanza cuando el documento de un cliente ya está registrado.
 */
public class ClienteDuplicadoException extends RecursoDuplicadoException {

    public ClienteDuplicadoException(String documento) {
        super("Ya existe un cliente con el documento: " + documento);
    }
}
