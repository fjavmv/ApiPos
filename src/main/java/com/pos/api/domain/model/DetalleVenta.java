package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Línea de una venta. Guarda los precios históricos al momento de la transacción.
 */
public class DetalleVenta extends BaseDomain {
    private UUID detalleVentaId;
    private UUID ventaId;
    private UUID productoId;
    private String productoNombre;
    private String productoSku;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoItem;
    private BigDecimal subtotal;

    public UUID getDetalleVentaId() {
        return detalleVentaId;
    }

    public void setDetalleVentaId(UUID detalleVentaId) {
        this.detalleVentaId = detalleVentaId;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }

    public UUID getProductoId() {
        return productoId;
    }

    public void setProductoId(UUID productoId) {
        this.productoId = productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public String getProductoSku() {
        return productoSku;
    }

    public void setProductoSku(String productoSku) {
        this.productoSku = productoSku;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getDescuentoItem() {
        return descuentoItem;
    }

    public void setDescuentoItem(BigDecimal descuentoItem) {
        this.descuentoItem = descuentoItem;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
