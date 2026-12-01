package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarProductoUseCase;
import com.pos.api.application.usecase.CrearProductoUseCase;
import com.pos.api.application.usecase.ConsultarProductosUseCase;
import com.pos.api.application.usecase.EliminarProductoUseCase;
import com.pos.api.domain.model.Producto;
import com.pos.api.web.dto.ProductoRequest;
import com.pos.api.web.dto.ProductoResponse;
import com.pos.api.web.mapper.ProductoRequestMapper;
import com.pos.api.web.mapper.ProductoResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * API REST de productos bajo {@code /api/productos}.
 * Solo traduce HTTP a casos de uso; las reglas de negocio viven en el dominio.
 *
 * <p>{@code @RestController} combina {@code @Controller} y {@code @ResponseBody}
 * para serializar las respuestas a JSON. {@code @RequestMapping} fija la ruta base
 * y {@code @Valid} dispara las validaciones del DTO de entrada.</p>
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoRequestMapper productoRequestMapper;
    private final CrearProductoUseCase crearProductoUseCase;
    private final ConsultarProductosUseCase consultarProductosUseCase;
    private final ProductoResponseMapper productoResponseMapper;
    private final ActualizarProductoUseCase actualizarProductoUseCase;
    private final EliminarProductoUseCase eliminarProductoUseCase;

    public ProductoController(ProductoRequestMapper productoRequestMapper, CrearProductoUseCase crearProductoUseCase, ProductoResponseMapper productoResponseMapper, ConsultarProductosUseCase consultarProductosUseCase, ActualizarProductoUseCase actualizarProductoUseCase, EliminarProductoUseCase eliminarProductoUseCase) {
        this.productoRequestMapper = productoRequestMapper;
        this.crearProductoUseCase = crearProductoUseCase;
        this.productoResponseMapper = productoResponseMapper;
        this.consultarProductosUseCase = consultarProductosUseCase;
        this.actualizarProductoUseCase = actualizarProductoUseCase;
        this.eliminarProductoUseCase = eliminarProductoUseCase;
    }
    /**
     * Crea un producto.
     *
     * @return 201 con el producto creado; 400 si la validación falla;
     *         409 si el SKU o el código de barras ya existen
     */
    @PostMapping
    public ResponseEntity<ProductoResponse> createProducto(@Valid @RequestBody ProductoRequest productoRequest) {
        Producto producto = productoRequestMapper.toDomain(productoRequest);
        Producto guardarProducto = crearProductoUseCase.execute(producto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(productoResponseMapper.toResponse(guardarProducto));

    }
    /** Lista todos los productos; responde 200 con una lista vacía si no hay registros. */
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> getProductos() {
        List<ProductoResponse> productoResponses = consultarProductosUseCase.execute()
                .stream()
                .map(productoResponseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(productoResponses);
    }
    /** Busca un producto por id; responde 200 o 404 si no existe. */
    @GetMapping("/{productoId}")
    public ResponseEntity<ProductoResponse> getProductoById(@PathVariable UUID productoId) {
        return toResponseEntity(consultarProductosUseCase.byId(productoId));
    }

    /** Busca un producto por SKU; responde 200 o 404 si no existe. */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductoResponse> getProductosBySku(@PathVariable String sku) {
        return toResponseEntity(consultarProductosUseCase.bySku(sku));
    }

    /** Busca un producto por código de barras; responde 200 o 404 si no existe. */
    @GetMapping("/codigo-barras/{codigoBarras}")
    public ResponseEntity<ProductoResponse> getProductosByCodigoBarras(@PathVariable String codigoBarras) {
        return toResponseEntity(consultarProductosUseCase.byCodigoBarras(codigoBarras));
    }

    /** Busca un producto por nombre exacto; responde 200 o 404 si no existe. */
    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<ProductoResponse> getProductosByNombre(@PathVariable String nombre) {
        return toResponseEntity(consultarProductosUseCase.byNombre(nombre));
    }

    /**
     * Actualiza un producto existente.
     *
     * @return 200 con el producto actualizado; 400 si la validación falla;
     *         404 si el id no existe; 409 si el SKU o el código de barras ya pertenecen a otro producto
     */
    @PutMapping("/{productoId}")
    public ResponseEntity<ProductoResponse> updateProducto(@PathVariable UUID productoId, @Valid @RequestBody ProductoRequest productoRequest) {
        Producto producto = productoRequestMapper.toDomain(productoRequest);
        Producto actualizado = actualizarProductoUseCase.actualizar(productoId,producto);
        return ResponseEntity.ok(productoResponseMapper.toResponse(actualizado));
    }

    /**
     * Aplica borrado lógico al producto.
     *
     * @return 204 sin cuerpo; 404 si el id no existe
     */
    @DeleteMapping("/{productoId}")
    public ResponseEntity<Void> deleteProducto(@PathVariable UUID productoId) {
         eliminarProductoUseCase.eliminar(productoId);
         return ResponseEntity.noContent().build();
    }

    /** Convierte un resultado opcional en 200 con cuerpo o 404 sin cuerpo. */
    private ResponseEntity<ProductoResponse> toResponseEntity(Optional<Producto> producto) {
        return producto.map(p -> ResponseEntity.ok(productoResponseMapper.toResponse(p)))
                .orElse(ResponseEntity.notFound().build());
    }

}
