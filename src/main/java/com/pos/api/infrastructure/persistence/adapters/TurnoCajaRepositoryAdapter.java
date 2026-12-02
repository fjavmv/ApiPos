package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.EstadoTurnoCaja;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.TurnoCajaEntity;
import com.pos.api.infrastructure.persistence.irepository.ITurnoCajaJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.TurnoCajaMapper;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa el puerto de dominio de turnos de caja.
 */
@Component
public class TurnoCajaRepositoryAdapter implements ITurnoCajaRepositoryPort {

    private final ITurnoCajaJpaRepository repository;
    private final TurnoCajaMapper turnoCajaMapper;
    private final EntityManager entityManager;

    public TurnoCajaRepositoryAdapter(ITurnoCajaJpaRepository repository,
                                      TurnoCajaMapper turnoCajaMapper,
                                      EntityManager entityManager) {
        this.repository = repository;
        this.turnoCajaMapper = turnoCajaMapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<TurnoCaja> buscar(EstadoTurnoCaja estado, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "fechaApertura"));
        Page<TurnoCajaEntity> page = repository.buscar(
                estado == null ? "" : estado.getValor(),
                pageable);
        List<TurnoCaja> contenido = page.getContent().stream()
                .map(turnoCajaMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    /** Guarda el turno y lo relee para devolver el nombre del usuario de apertura. */
    @Override
    @Transactional
    public TurnoCaja save(TurnoCaja turno) {
        TurnoCajaEntity guardado = repository.saveAndFlush(turnoCajaMapper.toEntity(turno));
        entityManager.clear();
        return repository.findByTurnoCajaId(guardado.getTurnoCajaId())
                .map(turnoCajaMapper::toDomain)
                .orElseGet(() -> turnoCajaMapper.toDomain(guardado));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TurnoCaja> findById(UUID turnoCajaId) {
        return repository.findByTurnoCajaId(turnoCajaId).map(turnoCajaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TurnoCaja> findAbierto() {
        return repository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurnoCaja.ABIERTO.getValor())
                .map(turnoCajaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsAbierto() {
        return repository.existsByEstado(EstadoTurnoCaja.ABIERTO.getValor());
    }
}
