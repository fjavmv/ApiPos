package com.pos.api.domain.exception;

/**
 * Se lanza cuando el nombre de un rol ya está registrado.
 */
public class RolDuplicadoException extends RecursoDuplicadoException {

    public RolDuplicadoException(String nombre) {
        super("Ya existe un rol con el nombre: " + nombre);
    }
}
