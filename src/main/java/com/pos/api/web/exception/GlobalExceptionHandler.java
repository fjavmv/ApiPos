package com.pos.api.web.exception;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.RecursoDuplicadoException;
import com.pos.api.domain.exception.RecursoNoEncontradoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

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

    /** Cuerpo JSON ausente o mal formado: responde 400. */
    @ExceptionHandler(value = {HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, Object>> handleCuerpoInvalido(HttpMessageNotReadableException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", "El cuerpo de la solicitud no es válido.");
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

    /** Violaciones de integridad detectadas por la base de datos (por ejemplo, una
     * restricción única que la validación de aplicación no alcanzó a cubrir): responde 409. */
    @ExceptionHandler(value = {DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, Object>> handleIntegridad(DataIntegrityViolationException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("errors", "El registro entra en conflicto con datos existentes.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /** Ruta inexistente: responde 404 en JSON en lugar de 500. */
    @ExceptionHandler(value = {NoResourceFoundException.class})
    public ResponseEntity<Map<String, Object>> handleRutaInexistente(NoResourceFoundException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("errors", "No existe el recurso solicitado.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /** Método HTTP no soportado por el recurso: responde 405. */
    @ExceptionHandler(value = {HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<Map<String, Object>> handleMetodoNoSoportado(HttpRequestMethodNotSupportedException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.METHOD_NOT_ALLOWED.value());
        body.put("errors", "Método HTTP no permitido para este recurso.");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    /** Content-Type no soportado: responde 415. */
    @ExceptionHandler(value = {HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<Map<String, Object>> handleTipoContenido(HttpMediaTypeNotSupportedException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
        body.put("errors", "Tipo de contenido no soportado.");
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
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
