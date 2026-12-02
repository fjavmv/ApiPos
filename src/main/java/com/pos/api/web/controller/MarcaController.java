package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarMarcaUseCase;
import com.pos.api.application.usecase.ConsultarMarcasUseCase;
import com.pos.api.application.usecase.CrearMarcaUseCase;
import com.pos.api.application.usecase.EliminarMarcaUseCase;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Pagina;
import com.pos.api.web.dto.MarcaCreateRequest;
import com.pos.api.web.dto.MarcaResponse;
import com.pos.api.web.dto.MarcaUpdateRequest;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.mapper.MarcaRequestMapper;
import com.pos.api.web.mapper.MarcaResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de marcas bajo {@code /api/marcas}.
 */
@RestController
@RequestMapping("/api/marcas")
public class MarcaController {
    private final MarcaRequestMapper requestMapper;
    private final MarcaResponseMapper responseMapper;
    private final CrearMarcaUseCase crearMarcaUseCase;
    private final ConsultarMarcasUseCase consultarMarcasUseCase;
    private final ActualizarMarcaUseCase actualizarMarcaUseCase;
    private final EliminarMarcaUseCase eliminarMarcaUseCase;

    public MarcaController(MarcaRequestMapper requestMapper,
                           MarcaResponseMapper responseMapper,
                           CrearMarcaUseCase crearMarcaUseCase,
                           ConsultarMarcasUseCase consultarMarcasUseCase,
                           ActualizarMarcaUseCase actualizarMarcaUseCase,
                           EliminarMarcaUseCase eliminarMarcaUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearMarcaUseCase = crearMarcaUseCase;
        this.consultarMarcasUseCase = consultarMarcasUseCase;
        this.actualizarMarcaUseCase = actualizarMarcaUseCase;
        this.eliminarMarcaUseCase = eliminarMarcaUseCase;
    }

    /** Crea una marca; responde 201, 400 o 409 si el nombre ya existe. */
    @PostMapping
    public ResponseEntity<MarcaResponse> create(@Valid @RequestBody MarcaCreateRequest request) {
        Marca creada = crearMarcaUseCase.execute(requestMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creada));
    }

    /** Lista marcas de forma paginada, solo activas salvo {@code incluirInactivos=true}. */
    @GetMapping
    public ResponseEntity<PaginaResponse<MarcaResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Marca> pagina = consultarMarcasUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<MarcaResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca una marca por id; responde 200 o 404. */
    @GetMapping("/{marcaId}")
    public ResponseEntity<MarcaResponse> getById(@PathVariable UUID marcaId) {
        return toResponseEntity(consultarMarcasUseCase.byId(marcaId));
    }

    /** Actualiza una marca; responde 200, 400, 404 o 409. */
    @PutMapping("/{marcaId}")
    public ResponseEntity<MarcaResponse> update(@PathVariable UUID marcaId,
                                                @Valid @RequestBody MarcaUpdateRequest request) {
        Marca actualizada = actualizarMarcaUseCase.actualizar(marcaId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(actualizada));
    }

    /** Aplica borrado lógico; responde 204 o 404. */
    @DeleteMapping("/{marcaId}")
    public ResponseEntity<Void> delete(@PathVariable UUID marcaId) {
        eliminarMarcaUseCase.eliminar(marcaId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<MarcaResponse> toResponseEntity(Optional<Marca> marca) {
        return marca.map(m -> ResponseEntity.ok(responseMapper.toResponse(m)))
                .orElse(ResponseEntity.notFound().build());
    }
}
