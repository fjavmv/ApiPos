package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.VentaEntity;
import com.pos.api.infrastructure.persistence.projection.ResumenVentasProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de ventas.
 */
@Repository
public interface IVentaJpaRepository extends JpaRepository<VentaEntity, UUID> {

    @EntityGraph(attributePaths = {"cliente", "usuario"})
    @Query("""
            SELECT v FROM VentaEntity v
            LEFT JOIN v.cliente c
            WHERE (:estado = '' OR v.estado = :estado)
              AND (:turnoCajaId IS NULL OR v.turnoCaja.turnoCajaId = :turnoCajaId)
              AND (:clienteId IS NULL OR c.clienteId = :clienteId)
              AND (:filtro = ''
                   OR LOWER(v.numeroTicket) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(c.nombre, '')) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(c.documento, '')) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<VentaEntity> buscar(@Param("filtro") String filtro,
                             @Param("estado") String estado,
                             @Param("turnoCajaId") UUID turnoCajaId,
                             @Param("clienteId") UUID clienteId,
                             Pageable pageable);

    Optional<VentaEntity> findByNumeroTicket(String numeroTicket);

    @Query(value = "SELECT nextval('venta_ticket_seq')", nativeQuery = true)
    Long siguienteNumeroTicket();

    @Query("""
            SELECT COUNT(v) AS cantidadVentas,
                   COALESCE(SUM(v.subtotal), 0) AS subtotal,
                   COALESCE(SUM(v.totalDescuentos), 0) AS totalDescuentos,
                   COALESCE(SUM(v.totalImpuestos), 0) AS totalImpuestos,
                   COALESCE(SUM(v.total), 0) AS total
            FROM VentaEntity v
            WHERE v.estado = 'Completada'
              AND v.fechaVenta >= :desde
              AND v.fechaVenta < :hasta
            """)
    ResumenVentasProjection resumenVentas(@Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta);
}
