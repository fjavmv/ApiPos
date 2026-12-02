package com.pos.api.web.controller;

import com.pos.api.application.usecase.ConsultarMovimientosStockUseCase;
import com.pos.api.application.usecase.RegistrarMovimientoStockUseCase;
import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.web.dto.MovimientoStockCreateRequest;
import com.pos.api.web.dto.MovimientoStockResponse;
import com.pos.api.web.dto.PaginaResponse;
import com.pos.api.web.mapper.MovimientoStockRequestMapper;
import com.pos.api.web.mapper.MovimientoStockResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * API REST del Kardex de inventario bajo {@code /api/movimientos-stock}.
 * Los movimientos son inmutables: no se actualizan ni se eliminan.
 */
@RestController
@RequestMapping("/api/movimientos-stock")
public class MovimientoStockController {

    private final MovimientoStockRequestMapper requestMapper;
    private final MovimientoStockResponseMapper responseMapper;
    private final RegistrarMovimientoStockUseCase registrarMovimientoStockUseCase;
    private final ConsultarMovimientosStockUseCase consultarMovimientosStockUseCase;

    public MovimientoStockController(MovimientoStockRequestMapper requestMapper,
                                     MovimientoStockResponseMapper responseMapper,
                                     RegistrarMovimientoStockUseCase registrarMovimientoStockUseCase,
                                     ConsultarMovimientosStockUseCase consultarMovimientosStockUseCase) {
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.registrarMovimientoStockUseCase = registrarMovimientoStockUseCase;
        this.consultarMovimientosStockUseCase = consultarMovimientosStockUseCase;
    }

    /**
     * Registra un movimiento y actualiza el stock del producto.
     *
     * @return 201 con el movimiento y el stock resultante; 400 si los datos son inválidos
     *         o no hay stock suficiente; 404 si el producto no existe
     */
    @PostMapping
    public ResponseEntity<MovimientoStockResponse> create(@Valid @RequestBody MovimientoStockCreateRequest request) {
        MovimientoStock movimiento = requestMapper.toDomain(request);
        MovimientoStock guardado = registrarMovimientoStockUseCase.ejecutar(movimiento);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(guardado));
    }

    /**
     * Lista el Kardex de forma paginada, del movimiento más reciente al más antiguo.
     *
     * @param productoId producto a filtrar; si se omite, lista todos
     * @param tipo       ENTRADA, SALIDA o AJUSTE; si se omite, lista todos
     * @param q          texto a buscar en el motivo
     * @param page       número de página (desde 0)
     * @param size       cantidad de elementos por página (máximo 100)
     */
    @GetMapping
    public ResponseEntity<PaginaResponse<MovimientoStockResponse>> list(
            @RequestParam(required = false) UUID productoId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pagina<MovimientoStock> pagina = consultarMovimientosStockUseCase.buscar(
                productoId,
                TipoMovimientoStock.from(tipo),
                q,
                page,
                size);
        PaginaResponse<MovimientoStockResponse> respuesta = new PaginaResponse<>(
                pagina.contenido().stream().map(responseMapper::toResponse).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    /** Busca un movimiento por id; responde 200 o 404 si no existe. */
    @GetMapping("/{movimientoId}")
    public ResponseEntity<MovimientoStockResponse> getById(@PathVariable UUID movimientoId) {
        return toResponseEntity(consultarMovimientosStockUseCase.byId(movimientoId));
    }

    private ResponseEntity<MovimientoStockResponse> toResponseEntity(Optional<MovimientoStock> movimiento) {
        return movimiento.map(m -> ResponseEntity.ok(responseMapper.toResponse(m)))
                .orElse(ResponseEntity.notFound().build());
    }
}
