package com.pos.api.domain.port;

import com.pos.api.domain.model.EstadoVenta;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Venta;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de ventas.
 */
public interface IVentaRepositoryPort {

    /** Busca ventas de forma paginada con filtros opcionales. */
    Pagina<Venta> buscar(String filtro,
                         EstadoVenta estado,
                         UUID turnoCajaId,
                         UUID clienteId,
                         int pagina,
                         int tamano);

    /** Guarda una venta nueva con su detalle y sus pagos. */
    Venta save(Venta venta);

    /** Busca una venta con su detalle y sus pagos. */
    Optional<Venta> findById(UUID ventaId);

    /** Busca una venta por su número de ticket. */
    Optional<Venta> findByNumeroTicket(String numeroTicket);

    /** Obtiene el siguiente número secuencial de ticket. */
    long siguienteNumeroTicket();
}
