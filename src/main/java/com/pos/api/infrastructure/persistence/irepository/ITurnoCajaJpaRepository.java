package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.TurnoCajaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de turnos de caja.
 * {@code @EntityGraph} carga el usuario de apertura para evitar consultas N+1.
 */
@Repository
public interface ITurnoCajaJpaRepository extends JpaRepository<TurnoCajaEntity, UUID> {

    @EntityGraph(attributePaths = {"usuarioApertura"})
    @Query("""
            SELECT t FROM TurnoCajaEntity t
            WHERE (:estado = '' OR t.estado = :estado)
            """)
    Page<TurnoCajaEntity> buscar(@Param("estado") String estado, Pageable pageable);

    @EntityGraph(attributePaths = {"usuarioApertura"})
    Optional<TurnoCajaEntity> findByTurnoCajaId(UUID turnoCajaId);

    @EntityGraph(attributePaths = {"usuarioApertura"})
    Optional<TurnoCajaEntity> findFirstByEstadoOrderByFechaAperturaDesc(String estado);

    boolean existsByEstado(String estado);
}
