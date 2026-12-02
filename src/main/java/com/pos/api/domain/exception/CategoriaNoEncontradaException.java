package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando la categoría referenciada por un producto no existe.
 */
public class CategoriaNoEncontradaException extends RecursoNoEncontradoException {

    public CategoriaNoEncontradaException(UUID categoriaId) {
        super("No existe la categoría con id: " + categoriaId);
    }
}
