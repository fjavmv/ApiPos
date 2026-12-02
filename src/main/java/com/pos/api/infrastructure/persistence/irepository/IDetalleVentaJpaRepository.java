package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.DetalleVentaEntity;
import com.pos.api.infrastructure.persistence.projection.ProductoMasVendidoProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA del detalle de ventas para consultas agregadas.
 */
@Repository
public interface IDetalleVentaJpaRepository extends JpaRepository<DetalleVentaEntity, UUID> {

    @Query("""
            SELECT d.producto.productoId AS productoId,
                   d.producto.sku AS sku,
                   d.producto.nombre AS nombre,
                   SUM(d.cantidad) AS cantidadVendida,
                   COALESCE(SUM(d.subtotal), 0) AS totalVendido
            FROM DetalleVentaEntity d
            WHERE d.venta.estado = 'Completada'
              AND d.venta.fechaVenta >= :desde
              AND d.venta.fechaVenta < :hasta
            GROUP BY d.producto.productoId, d.producto.sku, d.producto.nombre
            ORDER BY SUM(d.cantidad) DESC, SUM(d.subtotal) DESC
            """)
    List<ProductoMasVendidoProjection> productosMasVendidos(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);
}
