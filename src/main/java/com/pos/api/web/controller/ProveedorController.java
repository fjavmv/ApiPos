package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarProveedorUseCase;
import com.pos.api.application.usecase.ConsultarProveedoresUseCase;
import com.pos.api.application.usecase.CrearProveedorUseCase;
import com.pos.api.application.usecase.EliminarProveedorUseCase;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.dto.ProveedorCreateRequest;
import com.pos.api.web.dto.ProveedorResponse;
import com.pos.api.web.dto.ProveedorUpdateRequest;
import com.pos.api.web.mapper.ProveedorRequestMapper;
import com.pos.api.web.mapper.ProveedorResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de proveedores bajo {@code /api/proveedores}.
 */
@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {
    private final ProveedorRequestMapper requestMapper;
    private final ProveedorResponseMapper responseMapper;
    private final CrearProveedorUseCase crearProveedorUseCase;
    private final ConsultarProveedoresUseCase consultarProveedoresUseCase;
    private final ActualizarProveedorUseCase actualizarProveedorUseCase;
    private final EliminarProveedorUseCase eliminarProveedorUseCase;

    public ProveedorController(ProveedorRequestMapper requestMapper,
                               ProveedorResponseMapper responseMapper,
                               CrearProveedorUseCase crearProveedorUseCase,
                               ConsultarProveedoresUseCase consultarProveedoresUseCase,
                               ActualizarProveedorUseCase actualizarProveedorUseCase,
                               EliminarProveedorUseCase eliminarProveedorUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearProveedorUseCase = crearProveedorUseCase;
        this.consultarProveedoresUseCase = consultarProveedoresUseCase;
        this.actualizarProveedorUseCase = actualizarProveedorUseCase;
        this.eliminarProveedorUseCase = eliminarProveedorUseCase;
    }

    /** Crea un proveedor; responde 201, 400 o 409 si el documento fiscal ya existe. */
    @PostMapping
    public ResponseEntity<ProveedorResponse> create(@Valid @RequestBody ProveedorCreateRequest request) {
        Proveedor creado = crearProveedorUseCase.execute(requestMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creado));
    }

    /** Lista proveedores de forma paginada, solo activos salvo {@code incluirInactivos=true}. */
    @GetMapping
    public ResponseEntity<PaginaResponse<ProveedorResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Proveedor> pagina = consultarProveedoresUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<ProveedorResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca un proveedor por id; responde 200 o 404. */
    @GetMapping("/{proveedorId}")
    public ResponseEntity<ProveedorResponse> getById(@PathVariable UUID proveedorId) {
        return toResponseEntity(consultarProveedoresUseCase.byId(proveedorId));
    }

    /** Actualiza un proveedor; responde 200, 400, 404 o 409. */
    @PutMapping("/{proveedorId}")
    public ResponseEntity<ProveedorResponse> update(@PathVariable UUID proveedorId,
                                                    @Valid @RequestBody ProveedorUpdateRequest request) {
        Proveedor actualizado = actualizarProveedorUseCase.actualizar(proveedorId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(actualizado));
    }

    /** Aplica borrado lógico; responde 204 o 404. */
    @DeleteMapping("/{proveedorId}")
    public ResponseEntity<Void> delete(@PathVariable UUID proveedorId) {
        eliminarProveedorUseCase.eliminar(proveedorId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<ProveedorResponse> toResponseEntity(Optional<Proveedor> proveedor) {
        return proveedor.map(p -> ResponseEntity.ok(responseMapper.toResponse(p)))
                .orElse(ResponseEntity.notFound().build());
    }
}
