package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarRolUseCase;
import com.pos.api.application.usecase.ConsultarRolesUseCase;
import com.pos.api.application.usecase.CrearRolUseCase;
import com.pos.api.application.usecase.EliminarRolUseCase;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Rol;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.dto.RolCreateRequest;
import com.pos.api.web.dto.RolResponse;
import com.pos.api.web.dto.RolUpdateRequest;
import com.pos.api.web.mapper.RolRequestMapper;
import com.pos.api.web.mapper.RolResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de roles bajo {@code /api/roles}.
 * Solo el rol Administrador puede gestionar roles.
 */
@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolRequestMapper requestMapper;
    private final RolResponseMapper responseMapper;
    private final CrearRolUseCase crearRolUseCase;
    private final ConsultarRolesUseCase consultarRolesUseCase;
    private final ActualizarRolUseCase actualizarRolUseCase;
    private final EliminarRolUseCase eliminarRolUseCase;

    public RolController(RolRequestMapper requestMapper,
                         RolResponseMapper responseMapper,
                         CrearRolUseCase crearRolUseCase,
                         ConsultarRolesUseCase consultarRolesUseCase,
                         ActualizarRolUseCase actualizarRolUseCase,
                         EliminarRolUseCase eliminarRolUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearRolUseCase = crearRolUseCase;
        this.consultarRolesUseCase = consultarRolesUseCase;
        this.actualizarRolUseCase = actualizarRolUseCase;
        this.eliminarRolUseCase = eliminarRolUseCase;
    }

    @PostMapping
    public ResponseEntity<RolResponse> create(@Valid @RequestBody RolCreateRequest request) {
        Rol creado = crearRolUseCase.execute(requestMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<PaginaResponse<RolResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Rol> pagina = consultarRolesUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<RolResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{rolId}")
    public ResponseEntity<RolResponse> getById(@PathVariable UUID rolId) {
        return toResponseEntity(consultarRolesUseCase.byId(rolId));
    }

    @PutMapping("/{rolId}")
    public ResponseEntity<RolResponse> update(@PathVariable UUID rolId,
                                              @Valid @RequestBody RolUpdateRequest request) {
        Rol actualizado = actualizarRolUseCase.actualizar(rolId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(actualizado));
    }

    @DeleteMapping("/{rolId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rolId) {
        eliminarRolUseCase.eliminar(rolId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<RolResponse> toResponseEntity(Optional<Rol> rol) {
        return rol.map(r -> ResponseEntity.ok(responseMapper.toResponse(r)))
                .orElse(ResponseEntity.notFound().build());
    }
}
