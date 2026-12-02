package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el método de pago solicitado no existe.
 */
public class MetodoPagoNoEncontradoException extends RecursoNoEncontradoException {

    public MetodoPagoNoEncontradoException(UUID metodoPagoId) {
        super("No existe el método de pago con el id: " + metodoPagoId);
    }
}
