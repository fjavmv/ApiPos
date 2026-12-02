package com.pos.api.domain.exception;

import java.util.UUID;

/**
 * Se lanza cuando el proveedor referenciado por un producto no existe.
 */
public class ProveedorNoEncontradoException extends RecursoNoEncontradoException {

    public ProveedorNoEncontradoException(UUID proveedorId) {
        super("No existe el proveedor con id: " + proveedorId);
    }
}
