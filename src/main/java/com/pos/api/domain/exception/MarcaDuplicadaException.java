package com.pos.api.domain.exception;

/**
 * Se lanza cuando el nombre de una marca ya está registrado.
 */
public class MarcaDuplicadaException extends RecursoDuplicadoException {

    public MarcaDuplicadaException(String nombre) {
        super("Ya existe una marca con el nombre: " + nombre);
    }
}
