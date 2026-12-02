package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.PagoEntity;
import com.pos.api.infrastructure.persistence.projection.ResumenVentasPorMetodoPagoProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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

    @Query("""
            SELECT p.metodoPago.metodoPagoId AS metodoPagoId,
                   p.metodoPago.nombre AS metodoPago,
                   COUNT(p) AS cantidadPagos,
                   COALESCE(SUM(p.monto), 0) AS total
            FROM PagoEntity p
            WHERE p.venta.estado = 'Completada'
              AND p.venta.fechaVenta >= :desde
              AND p.venta.fechaVenta < :hasta
            GROUP BY p.metodoPago.metodoPagoId, p.metodoPago.nombre
            ORDER BY SUM(p.monto) DESC, p.metodoPago.nombre ASC
            """)
    List<ResumenVentasPorMetodoPagoProjection> resumenPorMetodoPago(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    @Query("""
            SELECT p.metodoPago.metodoPagoId AS metodoPagoId,
                   p.metodoPago.nombre AS metodoPago,
                   COUNT(p) AS cantidadPagos,
                   COALESCE(SUM(p.monto), 0) AS total
            FROM PagoEntity p
            WHERE p.venta.estado = 'Completada'
              AND p.venta.turnoCaja.turnoCajaId = :turnoCajaId
            GROUP BY p.metodoPago.metodoPagoId, p.metodoPago.nombre
            ORDER BY SUM(p.monto) DESC, p.metodoPago.nombre ASC
            """)
    List<ResumenVentasPorMetodoPagoProjection> resumenPorMetodoPagoDeTurno(
            @Param("turnoCajaId") UUID turnoCajaId);
}
