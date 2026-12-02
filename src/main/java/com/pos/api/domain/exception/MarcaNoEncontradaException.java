package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando la marca referenciada por un producto no existe.
 */
public class MarcaNoEncontradaException extends RecursoNoEncontradoException {

    public MarcaNoEncontradaException(UUID marcaId) {
        super("No existe la marca con id: " + marcaId);
    }
}
