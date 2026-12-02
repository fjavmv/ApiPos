package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando la venta solicitada no existe.
 */
public class VentaNoEncontradaException extends RecursoNoEncontradoException {

    public VentaNoEncontradaException(UUID ventaId) {
        super("No existe la venta con el id: " + ventaId);
    }
}
