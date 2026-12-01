package com.pos.api.domain.exception;

/**
 * Se lanza cuando un producto intenta reutilizar un SKU o código de barras ya registrado.
 * El manejador web la traduce a HTTP 409.
 */
public class ProductoDuplicadoException extends RuntimeException {
    public ProductoDuplicadoException(String message) {
        super(message);
    }
}
