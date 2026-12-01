package com.pos.api.domain.exception;

/**
 * Se lanza cuando el producto solicitado no existe.
 * El manejador web la traduce a HTTP 404.
 */
public class ProductoNoEncontradoException  extends  RuntimeException{

    public ProductoNoEncontradoException(String mensaje){
        super(mensaje);
    }
}
