package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.infrastructure.persistence.entity.MovimientoStockEntity;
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
 * Repositorio Spring Data JPA del Kardex de inventario.
 */
@Repository
public interface IMovimientoStockJpaRepository extends JpaRepository<MovimientoStockEntity, UUID> {

    @EntityGraph(attributePaths = {"producto"})
    @Query("""
            SELECT m FROM MovimientoStockEntity m
            WHERE (:productoId IS NULL OR m.producto.productoId = :productoId)
              AND (:tipo IS NULL OR m.tipo = :tipo)
              AND (:filtro = '' OR LOWER(m.motivo) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<MovimientoStockEntity> buscar(@Param("productoId") UUID productoId,
                                       @Param("tipo") TipoMovimientoStock tipo,
                                       @Param("filtro") String filtro,
                                       Pageable pageable);

    @EntityGraph(attributePaths = {"producto"})
    Optional<MovimientoStockEntity> findByMovimientoId(UUID movimientoId);
}
