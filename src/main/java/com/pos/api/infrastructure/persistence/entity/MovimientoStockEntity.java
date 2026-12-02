package com.pos.api.infrastructure.persistence.entity;

import com.pos.api.domain.model.TipoMovimientoStock;
import jakarta.persistence.*;

import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code movimientos_stock}.
 *
 * <p>{@code usuario_id} y {@code venta_id} se guardan como UUID simples hasta que existan
 * las tablas {@code usuarios} y {@code ventas}; sus claves foráneas se agregarán en las
 * fases de seguridad y ventas.</p>
 */
@Entity
@Table(name = "movimientos_stock")
public class MovimientoStockEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID movimientoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductoEntity producto;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimientoStock tipo;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, length = 255)
    private String motivo;

    @Column(name = "venta_id")
    private UUID ventaId;

    public UUID getMovimientoId() {
        return movimientoId;
    }

    public void setMovimientoId(UUID movimientoId) {
        this.movimientoId = movimientoId;
    }

    public ProductoEntity getProducto() {
        return producto;
    }

    public void setProducto(ProductoEntity producto) {
        this.producto = producto;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public TipoMovimientoStock getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimientoStock tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }
}
