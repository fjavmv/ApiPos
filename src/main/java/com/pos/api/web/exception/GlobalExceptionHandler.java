package com.pos.api.web.exception;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.RecursoDuplicadoException;
import com.pos.api.domain.exception.RecursoNoEncontradoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    /** Parámetros con formato inválido (por ejemplo una fecha o un UUID): responde 400. */
    @ExceptionHandler(value = {MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, Object>> handleTipoParametro(MethodArgumentTypeMismatchException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", "Valor inválido para el parámetro '" + ex.getName() + "'.");
        return ResponseEntity.badRequest().body(body);
    }

    /** Reglas de negocio violadas (por ejemplo, stock insuficiente): responde 400. */
    @ExceptionHandler(value = {IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    /** Recursos inexistentes (catálogo, cliente, inventario, caja, venta, rol o usuario): responde 404. */
    @ExceptionHandler(value = {RecursoNoEncontradoException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RecursoNoEncontradoException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /** Operaciones sobre recursos ajenos sin permiso suficiente: responde 403. */
    @ExceptionHandler(value = {AccesoDenegadoException.class})
    public ResponseEntity<Map<String, Object>> handleAccesoDenegado(AccesoDenegadoException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    /** Registros duplicados (SKU, código de barras, nombre, documento, email o documento fiscal): responde 409. */
    @ExceptionHandler(value = {RecursoDuplicadoException.class})
    public ResponseEntity<Map<String, Object>> handleDuplicado(RecursoDuplicadoException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /**
     * Violaciones de integridad detectadas por la base de datos (por ejemplo, una
     * restricción única que la validación de aplicación no alcanzó a cubrir): responde 409.
     */
    @ExceptionHandler(value = {DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, Object>> handleIntegridad(DataIntegrityViolationException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("errors", "El registro entra en conflicto con datos existentes.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /** Fallback para excepciones no controladas: responde 500 sin exponer detalles internos. */
    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("errors", "Error del servidor.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
