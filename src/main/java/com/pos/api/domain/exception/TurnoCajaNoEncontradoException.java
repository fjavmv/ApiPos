package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el turno de caja solicitado no existe.
 */
public class TurnoCajaNoEncontradoException extends RecursoNoEncontradoException {

    public TurnoCajaNoEncontradoException(UUID turnoCajaId) {
        super("No existe el turno de caja con el id: " + turnoCajaId);
    }
}
