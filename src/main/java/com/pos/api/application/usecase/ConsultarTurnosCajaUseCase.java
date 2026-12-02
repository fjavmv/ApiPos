package com.pos.api.application.usecase;

import com.pos.api.domain.model.EstadoTurnoCaja;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar turnos de caja.
 */
@Service
public class ConsultarTurnosCajaUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarTurnosCajaUseCase.class);
    private static final int TAMANO_MAXIMO = 100;

    private final ITurnoCajaRepositoryPort repository;

    public ConsultarTurnosCajaUseCase(ITurnoCajaRepositoryPort repository) {
        this.repository = repository;
    }

    public Pagina<TurnoCaja> buscar(String estado, int pagina, int tamano) {
        EstadoTurnoCaja estadoSeguro = EstadoTurnoCaja.from(estado);
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        log.info("Buscando turnos estado='{}' pagina={} tamano={}",
                estadoSeguro, paginaSegura, tamanoSeguro);
        return repository.buscar(estadoSeguro, paginaSegura, tamanoSeguro);
    }

    public Optional<TurnoCaja> byId(UUID turnoCajaId) {
        return repository.findById(turnoCajaId);
    }

    public Optional<TurnoCaja> abierto() {
        return repository.findAbierto();
    }
}
