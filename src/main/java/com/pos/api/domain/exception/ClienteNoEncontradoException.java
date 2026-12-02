package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el cliente solicitado no existe.
 */
public class ClienteNoEncontradoException extends RecursoNoEncontradoException {

    public ClienteNoEncontradoException(UUID clienteId) {
        super("No existe el cliente con el id: " + clienteId);
    }
}
