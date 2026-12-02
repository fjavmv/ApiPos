package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.PagoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de pagos.
 */
@Repository
public interface IPagoJpaRepository extends JpaRepository<PagoEntity, UUID> {

    @Query("""
            SELECT COALESCE(SUM(p.monto), 0) FROM PagoEntity p
            WHERE p.venta.turnoCaja.turnoCajaId = :turnoCajaId
              AND p.venta.estado = 'Completada'
              AND LOWER(p.metodoPago.nombre) = 'efectivo'
            """)
    BigDecimal sumarEfectivoPorTurno(@Param("turnoCajaId") UUID turnoCajaId);
}
