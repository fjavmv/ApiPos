package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el rol solicitado no existe.
 */
public class RolNoEncontradoException extends RecursoNoEncontradoException {

    public RolNoEncontradoException(UUID rolId) {
        super("No existe el rol con el id: " + rolId);
    }
}
