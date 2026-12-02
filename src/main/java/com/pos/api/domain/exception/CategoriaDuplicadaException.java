package com.pos.api.domain.exception;

/**
 * Se lanza cuando el nombre de una categoría ya está registrado.
 */
public class CategoriaDuplicadaException extends RecursoDuplicadoException {

    public CategoriaDuplicadaException(String nombre) {
        super("Ya existe una categoría con el nombre: " + nombre);
    }
}
