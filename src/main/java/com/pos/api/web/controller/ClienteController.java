package com.pos.api.web.controller;

import com.pos.api.application.usecase.ActualizarClienteUseCase;
import com.pos.api.application.usecase.ConsultarClientesUseCase;
import com.pos.api.application.usecase.CrearClienteUseCase;
import com.pos.api.application.usecase.EliminarClienteUseCase;
import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.model.Pagina;
import com.pos.api.web.dto.ClienteCreateRequest;
import com.pos.api.web.dto.ClienteResponse;
import com.pos.api.web.dto.ClienteUpdateRequest;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.mapper.ClienteRequestMapper;
import com.pos.api.web.mapper.ClienteResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de clientes bajo {@code /api/clientes}.
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteRequestMapper requestMapper;
    private final ClienteResponseMapper responseMapper;
    private final CrearClienteUseCase crearClienteUseCase;
    private final ConsultarClientesUseCase consultarClientesUseCase;
    private final ActualizarClienteUseCase actualizarClienteUseCase;
    private final EliminarClienteUseCase eliminarClienteUseCase;

    public ClienteController(ClienteRequestMapper requestMapper,
                             ClienteResponseMapper responseMapper,
                             CrearClienteUseCase crearClienteUseCase,
                             ConsultarClientesUseCase consultarClientesUseCase,
                             ActualizarClienteUseCase actualizarClienteUseCase,
                             EliminarClienteUseCase eliminarClienteUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearClienteUseCase = crearClienteUseCase;
        this.consultarClientesUseCase = consultarClientesUseCase;
        this.actualizarClienteUseCase = actualizarClienteUseCase;
        this.eliminarClienteUseCase = eliminarClienteUseCase;
    }

    /** Crea un cliente; responde 201, 400 o 409 si el documento ya existe. */
    @PostMapping
    public ResponseEntity<ClienteResponse> create(@Valid @RequestBody ClienteCreateRequest request) {
        Cliente creado = crearClienteUseCase.execute(requestMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creado));
    }

    /** Lista clientes de forma paginada, solo activos salvo {@code incluirInactivos=true}. */
    @GetMapping
    public ResponseEntity<PaginaResponse<ClienteResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Cliente> pagina = consultarClientesUseCase.buscar(q, incluirInactivos, page, size);
        PaginaResponse<ClienteResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca un cliente por id; responde 200 o 404. */
    @GetMapping("/{clienteId}")
    public ResponseEntity<ClienteResponse> getById(@PathVariable UUID clienteId) {
        return toResponseEntity(consultarClientesUseCase.byId(clienteId));
    }

    /** Busca un cliente por documento exacto; responde 200 o 404. */
    @GetMapping("/documento/{documento}")
    public ResponseEntity<ClienteResponse> getByDocumento(@PathVariable String documento) {
        return toResponseEntity(consultarClientesUseCase.byDocumento(documento));
    }

    /** Actualiza un cliente; responde 200, 400, 404 o 409. */
    @PutMapping("/{clienteId}")
    public ResponseEntity<ClienteResponse> update(@PathVariable UUID clienteId,
                                                  @Valid @RequestBody ClienteUpdateRequest request) {
        Cliente actualizado = actualizarClienteUseCase.actualizar(clienteId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(actualizado));
    }

    /** Aplica borrado lógico; responde 204 o 404. */
    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> delete(@PathVariable UUID clienteId) {
        eliminarClienteUseCase.eliminar(clienteId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<ClienteResponse> toResponseEntity(Optional<Cliente> cliente) {
        return cliente.map(c -> ResponseEntity.ok(responseMapper.toResponse(c)))
                .orElse(ResponseEntity.notFound().build());
    }
}
