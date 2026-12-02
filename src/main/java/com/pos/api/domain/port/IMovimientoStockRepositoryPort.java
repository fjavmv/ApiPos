package com.pos.api.domain.port;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TipoMovimientoStock;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para el Kardex de inventario.
 */
public interface IMovimientoStockRepositoryPort {

    /** Guarda un movimiento de stock. */
    MovimientoStock save(MovimientoStock movimiento);

    /** Busca un movimiento por su identificador. */
    Optional<MovimientoStock> findById(UUID movimientoId);

    /**
     * Busca movimientos de forma paginada y ordenada del más reciente al más antiguo.
     *
     * @param productoId producto a filtrar; {@code null} lista todos
     * @param tipo       tipo de movimiento a filtrar; {@code null} lista todos
     * @param filtro     texto libre sobre el motivo; {@code null} o vacío lista todos
     * @param pagina     número de página (desde 0)
     * @param tamano     cantidad de elementos por página
     */
    Pagina<MovimientoStock> buscar(UUID productoId,
                                   TipoMovimientoStock tipo,
                                   String filtro,
                                   int pagina,
                                   int tamano);
}
