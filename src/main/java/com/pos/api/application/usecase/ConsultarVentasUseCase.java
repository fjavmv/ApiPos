package com.pos.api.application.usecase;

import com.pos.api.domain.model.EstadoVenta;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Venta;
import com.pos.api.domain.port.IVentaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar ventas.
 */
@Service
public class ConsultarVentasUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarVentasUseCase.class);
    private static final int TAMANO_MAXIMO = 100;

    private final IVentaRepositoryPort repository;

    public ConsultarVentasUseCase(IVentaRepositoryPort repository) {
        this.repository = repository;
    }

    public Pagina<Venta> buscar(String filtro,
                                String estado,
                                UUID turnoCajaId,
                                UUID clienteId,
                                int pagina,
                                int tamano) {
        EstadoVenta estadoSeguro = EstadoVenta.from(estado);
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        String filtroSeguro = (filtro == null || filtro.isBlank()) ? null : filtro.trim();
        log.info("Buscando ventas filtro='{}' estado='{}' turno='{}' cliente='{}' pagina={} tamano={}",
                filtroSeguro, estadoSeguro, turnoCajaId, clienteId, paginaSegura, tamanoSeguro);
        return repository.buscar(filtroSeguro, estadoSeguro, turnoCajaId, clienteId,
                paginaSegura, tamanoSeguro);
    }

    public Optional<Venta> byId(UUID ventaId) {
        return repository.findById(ventaId);
    }

    public Optional<Venta> byNumeroTicket(String numeroTicket) {
        if (numeroTicket == null || numeroTicket.isBlank()) {
            return Optional.empty();
        }
        return repository.findByNumeroTicket(numeroTicket.trim().toUpperCase(Locale.ROOT));
    }
}
