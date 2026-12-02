package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarCategoriaUseCase;
import com.pos.api.application.usecase.ConsultarCategoriasUseCase;
import com.pos.api.application.usecase.CrearCategoriaUseCase;
import com.pos.api.application.usecase.EliminarCategoriaUseCase;
import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Pagina;
import com.pos.api.web.dto.CategoriaCreateRequest;
import com.pos.api.web.dto.CategoriaResponse;
import com.pos.api.web.dto.CategoriaUpdateRequest;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.mapper.CategoriaRequestMapper;
import com.pos.api.web.mapper.CategoriaResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de categorías bajo {@code /api/categorias}.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaRequestMapper requestMapper;
    private final CategoriaResponseMapper responseMapper;
    private final CrearCategoriaUseCase crearCategoriaUseCase;
    private final ConsultarCategoriasUseCase consultarCategoriasUseCase;
    private final ActualizarCategoriaUseCase actualizarCategoriaUseCase;
    private final EliminarCategoriaUseCase eliminarCategoriaUseCase;

    public CategoriaController(CategoriaRequestMapper requestMapper,
                               CategoriaResponseMapper responseMapper,
                               CrearCategoriaUseCase crearCategoriaUseCase,
                               ConsultarCategoriasUseCase consultarCategoriasUseCase,
                               ActualizarCategoriaUseCase actualizarCategoriaUseCase,
                               EliminarCategoriaUseCase eliminarCategoriaUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearCategoriaUseCase = crearCategoriaUseCase;
        this.consultarCategoriasUseCase = consultarCategoriasUseCase;
        this.actualizarCategoriaUseCase = actualizarCategoriaUseCase;
        this.eliminarCategoriaUseCase = eliminarCategoriaUseCase;
    }

    /** Crea una categoría; responde 201, 400 o 409 si el nombre ya existe. */
    @PostMapping
    public ResponseEntity<CategoriaResponse> create(@Valid @RequestBody CategoriaCreateRequest request) {
        Categoria creada = crearCategoriaUseCase.execute(requestMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creada));
    }

    /** Lista categorías de forma paginada, solo activas salvo {@code incluirInactivos=true}. */
    @GetMapping
    public ResponseEntity<PaginaResponse<CategoriaResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Categoria> pagina = consultarCategoriasUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<CategoriaResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca una categoría por id; responde 200 o 404. */
    @GetMapping("/{categoriaId}")
    public ResponseEntity<CategoriaResponse> getById(@PathVariable UUID categoriaId) {
        return toResponseEntity(consultarCategoriasUseCase.byId(categoriaId));
    }

    /** Actualiza una categoría; responde 200, 400, 404 o 409. */
    @PutMapping("/{categoriaId}")
    public ResponseEntity<CategoriaResponse> update(@PathVariable UUID categoriaId,
                                                    @Valid @RequestBody CategoriaUpdateRequest request) {
        Categoria actualizada = actualizarCategoriaUseCase.actualizar(categoriaId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(actualizada));
    }

    /** Aplica borrado lógico; responde 204 o 404. */
    @DeleteMapping("/{categoriaId}")
    public ResponseEntity<Void> delete(@PathVariable UUID categoriaId) {
        eliminarCategoriaUseCase.eliminar(categoriaId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<CategoriaResponse> toResponseEntity(Optional<Categoria> categoria) {
        return categoria.map(c -> ResponseEntity.ok(responseMapper.toResponse(c)))
                .orElse(ResponseEntity.notFound().build());
    }
}
