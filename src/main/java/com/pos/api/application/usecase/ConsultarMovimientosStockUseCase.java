package com.pos.api.application.usecase;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar el Kardex de inventario.
 */
@Service
public class ConsultarMovimientosStockUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarMovimientosStockUseCase.class);
    private static final int TAMANO_MAXIMO = 100;

    private final IMovimientoStockRepositoryPort repository;

    public ConsultarMovimientosStockUseCase(IMovimientoStockRepositoryPort repository) {
        this.repository = repository;
    }

    public Pagina<MovimientoStock> buscar(UUID productoId,
                                          TipoMovimientoStock tipo,
                                          String filtro,
                                          int pagina,
                                          int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        String filtroSeguro = (filtro == null || filtro.isBlank()) ? null : filtro.trim();
        log.info("Buscando movimientos productoId={} tipo={} filtro='{}' pagina={} tamano={}",
                productoId, tipo, filtroSeguro, paginaSegura, tamanoSeguro);
        return repository.buscar(productoId, tipo, filtroSeguro, paginaSegura, tamanoSeguro);
    }

    public Optional<MovimientoStock> byId(UUID movimientoId) {
        return repository.findById(movimientoId);
    }
}
