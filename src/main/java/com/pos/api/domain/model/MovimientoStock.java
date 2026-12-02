package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Movimiento de inventario del Kardex.
 * Valida sus datos y aplica el efecto correspondiente sobre el producto.
 */
public class MovimientoStock extends BaseDomain {
    private UUID movimientoId;
    private UUID productoId;
    private String productoNombre;
    private String productoSku;
    private TipoMovimientoStock tipo;
    private Integer cantidad;
    private String motivo;
    private UUID usuarioId;
    private UUID ventaId;
    private Integer stockActualResultante;

    /**
     * Valida los datos mínimos del movimiento.
     *
     * @throws IllegalArgumentException si falta un dato obligatorio o la cantidad es inválida
     */
    public void validar() {
        if (productoId == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio.");
        }
        if (cantidad == null) {
            throw new IllegalArgumentException("La cantidad es obligatoria.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo es obligatorio.");
        }
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa.");
        }
        if (tipo != TipoMovimientoStock.AJUSTE && cantidad == 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
    }

    /**
     * Aplica el movimiento al producto recibido.
     *
     * @throws IllegalArgumentException si una salida supera el stock disponible
     */
    public void aplicarA(Producto producto) {
        switch (tipo) {
            case ENTRADA -> producto.agregarStock(cantidad);
            case SALIDA -> producto.descontarStock(cantidad);
            case AJUSTE -> producto.ajustarStock(cantidad);
        }
    }

    public UUID getMovimientoId() {
        return movimientoId;
    }

    public void setMovimientoId(UUID movimientoId) {
        this.movimientoId = movimientoId;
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

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }

    public Integer getStockActualResultante() {
        return stockActualResultante;
    }

    public void setStockActualResultante(Integer stockActualResultante) {
        this.stockActualResultante = stockActualResultante;
    }
}
