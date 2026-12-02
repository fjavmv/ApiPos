package com.pos.api.domain.exception;

/**
 * Se lanza cuando el SKU o el código de barras de un producto ya están registrados.
 */
public class ProductoDuplicadoException extends RecursoDuplicadoException {

    public ProductoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
