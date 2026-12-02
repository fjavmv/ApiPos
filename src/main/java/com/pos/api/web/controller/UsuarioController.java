package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarUsuarioUseCase;
import com.pos.api.application.usecase.ConsultarUsuariosUseCase;
import com.pos.api.application.usecase.CrearUsuarioUseCase;
import com.pos.api.application.usecase.EliminarUsuarioUseCase;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Usuario;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.dto.UsuarioCreateRequest;
import com.pos.api.web.dto.UsuarioResponse;
import com.pos.api.web.dto.UsuarioUpdateRequest;
import com.pos.api.web.mapper.UsuarioRequestMapper;
import com.pos.api.web.mapper.UsuarioResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de usuarios bajo {@code /api/usuarios}.
 * Solo el rol Administrador puede gestionar usuarios.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRequestMapper requestMapper;
    private final UsuarioResponseMapper responseMapper;
    private final CrearUsuarioUseCase crearUsuarioUseCase;
    private final ConsultarUsuariosUseCase consultarUsuariosUseCase;
    private final ActualizarUsuarioUseCase actualizarUsuarioUseCase;
    private final EliminarUsuarioUseCase eliminarUsuarioUseCase;

    public UsuarioController(UsuarioRequestMapper requestMapper,
                             UsuarioResponseMapper responseMapper,
                             CrearUsuarioUseCase crearUsuarioUseCase,
                             ConsultarUsuariosUseCase consultarUsuariosUseCase,
                             ActualizarUsuarioUseCase actualizarUsuarioUseCase,
                             EliminarUsuarioUseCase eliminarUsuarioUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearUsuarioUseCase = crearUsuarioUseCase;
        this.consultarUsuariosUseCase = consultarUsuariosUseCase;
        this.actualizarUsuarioUseCase = actualizarUsuarioUseCase;
        this.eliminarUsuarioUseCase = eliminarUsuarioUseCase;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> create(@Valid @RequestBody UsuarioCreateRequest request) {
        Usuario creado = crearUsuarioUseCase.execute(
                requestMapper.toDomain(request),
                request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<PaginaResponse<UsuarioResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Usuario> pagina = consultarUsuariosUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<UsuarioResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<UsuarioResponse> getById(@PathVariable UUID usuarioId) {
        return toResponseEntity(consultarUsuariosUseCase.byId(usuarioId));
    }

    @PutMapping("/{usuarioId}")
    public ResponseEntity<UsuarioResponse> update(@PathVariable UUID usuarioId,
                                                  @Valid @RequestBody UsuarioUpdateRequest request) {
        Usuario actualizado = actualizarUsuarioUseCase.actualizar(
                usuarioId,
                requestMapper.toDomain(request),
                request.password());
        return ResponseEntity.ok(responseMapper.toResponse(actualizado));
    }

    @DeleteMapping("/{usuarioId}")
    public ResponseEntity<Void> delete(@PathVariable UUID usuarioId) {
        eliminarUsuarioUseCase.eliminar(usuarioId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<UsuarioResponse> toResponseEntity(Optional<Usuario> usuario) {
        return usuario.map(u -> ResponseEntity.ok(responseMapper.toResponse(u)))
                .orElse(ResponseEntity.notFound().build());
    }
}
