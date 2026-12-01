package com.pos.api.web.exception;

import com.pos.api.domain.exception.ProductoDuplicadoException;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.*;

/**
 * Traduce las excepciones de la aplicación a respuestas JSON uniformes.
 *
 * <p>{@code @ControllerAdvice} aplica los manejadores a todos los controladores y
 * cada {@code @ExceptionHandler} declara el tipo de excepción que intercepta.</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    /** Errores de validación del DTO: responde 400 con la lista de campos inválidos. */
    @ExceptionHandler(value = {MethodArgumentNotValidException.class})
    public ResponseEntity<Map<String,Object>> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    /** Reglas de negocio violadas (por ejemplo, stock insuficiente): responde 400. */
    @ExceptionHandler(value = {IllegalArgumentException.class})
    public ResponseEntity<Map<String,Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    /** Fallback para excepciones no controladas: responde 500 sin exponer detalles internos. */
    @ExceptionHandler(value = {Exception.class})
    public  ResponseEntity<Map<String,Object>> handleGeneric(Exception ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("errors", "Error del servidor.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /** Producto inexistente: responde 404 con el mensaje de la excepción. */
    @ExceptionHandler(value = {ProductoNoEncontradoException.class})
    public  ResponseEntity<Map<String,Object>> handleNotFound(ProductoNoEncontradoException ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /** SKU o código de barras duplicado: responde 409. */
    @ExceptionHandler(value = {ProductoDuplicadoException.class})
    public  ResponseEntity<Map<String,Object>> handleDuplicado(ProductoDuplicadoException ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }



}
