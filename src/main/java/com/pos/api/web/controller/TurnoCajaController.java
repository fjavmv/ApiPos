package com.pos.api.web.controller;

import com.pos.api.application.usecase.AbrirTurnoCajaUseCase;
import com.pos.api.application.usecase.CerrarTurnoCajaUseCase;
import com.pos.api.application.usecase.ConsultarTurnosCajaUseCase;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.dto.TurnoCajaAbrirRequest;
import com.pos.api.web.dto.TurnoCajaCerrarRequest;
import com.pos.api.web.dto.TurnoCajaResponse;
import com.pos.api.web.mapper.TurnoCajaResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST de caja y turnos bajo {@code /api/turnos-caja}.
 * El usuario de apertura se toma del token autenticado.
 */
@RestController
@RequestMapping("/api/turnos-caja")
public class TurnoCajaController {

    private final TurnoCajaResponseMapper responseMapper;
    private final AbrirTurnoCajaUseCase abrirTurnoCajaUseCase;
    private final CerrarTurnoCajaUseCase cerrarTurnoCajaUseCase;
    private final ConsultarTurnosCajaUseCase consultarTurnosCajaUseCase;

    public TurnoCajaController(TurnoCajaResponseMapper responseMapper,
                               AbrirTurnoCajaUseCase abrirTurnoCajaUseCase,
                               CerrarTurnoCajaUseCase cerrarTurnoCajaUseCase,
                               ConsultarTurnosCajaUseCase consultarTurnosCajaUseCase) {
        this.responseMapper = responseMapper;
        this.abrirTurnoCajaUseCase = abrirTurnoCajaUseCase;
        this.cerrarTurnoCajaUseCase = cerrarTurnoCajaUseCase;
        this.consultarTurnosCajaUseCase = consultarTurnosCajaUseCase;
    }

    /** Abre un turno; responde 201, 400 si ya hay uno abierto o 404 si el usuario no existe. */
    @PostMapping("/abrir")
    public ResponseEntity<TurnoCajaResponse> abrir(@Valid @RequestBody TurnoCajaAbrirRequest request,
                                                   Authentication authentication) {
        TurnoCaja abierto = abrirTurnoCajaUseCase.abrir(authentication.getName(), request.montoInicial());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(abierto));
    }

    /** Cierra un turno; responde 200, 400, 403 o 404. */
    @PutMapping("/{turnoCajaId}/cerrar")
    public ResponseEntity<TurnoCajaResponse> cerrar(@PathVariable UUID turnoCajaId,
                                                    @Valid @RequestBody TurnoCajaCerrarRequest request,
                                                    Authentication authentication) {
        TurnoCaja cerrado = cerrarTurnoCajaUseCase.cerrar(
                turnoCajaId, authentication.getName(), request.montoFinalReal());
        return ResponseEntity.ok(responseMapper.toResponse(cerrado));
    }

    /** Devuelve el turno abierto; responde 200 o 404 si no hay ninguno. */
    @GetMapping("/abierto")
    public ResponseEntity<TurnoCajaResponse> abierto() {
        return consultarTurnosCajaUseCase.abierto()
                .map(t -> ResponseEntity.ok(responseMapper.toResponse(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lista turnos paginados, del más reciente al más antiguo; permite filtrar por estado. */
    @GetMapping
    public ResponseEntity<PaginaResponse<TurnoCajaResponse>> list(
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<TurnoCaja> pagina = consultarTurnosCajaUseCase.buscar(estado, page, size);
        PaginaResponse<TurnoCajaResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca un turno por id; responde 200 o 404. */
    @GetMapping("/{turnoCajaId}")
    public ResponseEntity<TurnoCajaResponse> getById(@PathVariable UUID turnoCajaId) {
        return toResponseEntity(consultarTurnosCajaUseCase.byId(turnoCajaId));
    }

    private ResponseEntity<TurnoCajaResponse> toResponseEntity(Optional<TurnoCaja> turno) {
        return turno.map(t -> ResponseEntity.ok(responseMapper.toResponse(t)))
                .orElse(ResponseEntity.notFound().build());
    }
}
