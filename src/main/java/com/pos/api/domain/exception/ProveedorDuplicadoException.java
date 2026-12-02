package com.pos.api.domain.exception;

/**
 * Se lanza cuando el documento fiscal de un proveedor ya está registrado.
 */
public class ProveedorDuplicadoException extends RecursoDuplicadoException {

    public ProveedorDuplicadoException(String documentoFiscal) {
        super("Ya existe un proveedor con el documento fiscal: " + documentoFiscal);
    }
}
