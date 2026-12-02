package com.pos.api.domain.port;

import com.pos.api.domain.model.EstadoTurnoCaja;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TurnoCaja;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de turnos de caja.
 */
public interface ITurnoCajaRepositoryPort {

    /** Busca turnos de forma paginada, opcionalmente filtrados por estado. */
    Pagina<TurnoCaja> buscar(EstadoTurnoCaja estado, int pagina, int tamano);

    /** Guarda un turno nuevo o actualiza uno existente. */
    TurnoCaja save(TurnoCaja turno);

    /** Busca un turno por su identificador. */
    Optional<TurnoCaja> findById(UUID turnoCajaId);

    /** Devuelve el turno abierto, si existe. */
    Optional<TurnoCaja> findAbierto();

    /** Indica si ya hay un turno abierto. */
    boolean existsAbierto();
}
