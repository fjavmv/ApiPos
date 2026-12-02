package com.pos.api.web.controller;

import com.pos.api.application.usecase.AnularVentaUseCase;
import com.pos.api.application.usecase.ConsultarVentasUseCase;
import com.pos.api.application.usecase.CrearVentaUseCase;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Venta;
import com.pos.api.web.dto.AnularVentaRequest;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.dto.VentaCreateRequest;
import com.pos.api.web.dto.VentaResponse;
import com.pos.api.web.dto.VentaResumenResponse;
import com.pos.api.web.mapper.VentaRequestMapper;
import com.pos.api.web.mapper.VentaResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de ventas bajo {@code /api/ventas}.
 * El usuario y el turno de caja se resuelven en el servidor a partir del token autenticado
 * y del turno abierto, nunca desde el cuerpo de la petición.
 * La anulación está reservada al rol {@code Administrador}.
 */
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaRequestMapper requestMapper;
    private final VentaResponseMapper responseMapper;
    private final CrearVentaUseCase crearVentaUseCase;
    private final ConsultarVentasUseCase consultarVentasUseCase;
    private final AnularVentaUseCase anularVentaUseCase;

    public VentaController(VentaRequestMapper requestMapper,
                           VentaResponseMapper responseMapper,
                           CrearVentaUseCase crearVentaUseCase,
                           ConsultarVentasUseCase consultarVentasUseCase,
                           AnularVentaUseCase anularVentaUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.crearVentaUseCase = crearVentaUseCase;
        this.consultarVentasUseCase = consultarVentasUseCase;
        this.anularVentaUseCase = anularVentaUseCase;
    }

    /** Registra una venta completa; responde 201, 400 o 404. */
    @PostMapping
    public ResponseEntity<VentaResponse> create(@Valid @RequestBody VentaCreateRequest request,
                                                Authentication authentication) {
        Venta creada = crearVentaUseCase.ejecutar(
                requestMapper.toCommand(request), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(creada));
    }

    /** Lista ventas paginadas con filtros opcionales por texto, estado, turno o cliente. */
    @GetMapping
    public ResponseEntity<PaginaResponse<VentaResumenResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) UUID turnoCajaId,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<Venta> pagina = consultarVentasUseCase.buscar(
                q, estado, turnoCajaId, clienteId, page, size);
        PaginaResponse<VentaResumenResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResumen).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca una venta completa por id; responde 200 o 404. */
    @GetMapping("/{ventaId}")
    public ResponseEntity<VentaResponse> getById(@PathVariable UUID ventaId) {
        return toResponseEntity(consultarVentasUseCase.byId(ventaId));
    }

    /** Busca una venta completa por número de ticket; responde 200 o 404. */
    @GetMapping("/ticket/{numeroTicket}")
    public ResponseEntity<VentaResponse> getByTicket(@PathVariable String numeroTicket) {
        return toResponseEntity(consultarVentasUseCase.byNumeroTicket(numeroTicket));
    }

    /**
     * Anula una venta; solo Administrador y solo si el turno sigue abierto.
     * Responde 200, 400, 403 o 404.
     */
    @PostMapping("/{ventaId}/anular")
    public ResponseEntity<VentaResponse> anular(@PathVariable UUID ventaId,
                                                @Valid @RequestBody AnularVentaRequest request,
                                                Authentication authentication) {
        Venta anulada = anularVentaUseCase.anular(
                ventaId, authentication.getName(), request.motivo());
        return ResponseEntity.ok(responseMapper.toResponse(anulada));
    }

    private ResponseEntity<VentaResponse> toResponseEntity(Optional<Venta> venta) {
        return venta.map(v -> ResponseEntity.ok(responseMapper.toResponse(v)))
                .orElse(ResponseEntity.notFound().build());
    }
}
