package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pago aplicado a una venta. Varios pagos permiten tickets con pago mixto.
 */
public class Pago extends BaseDomain {
    private UUID pagoId;
    private UUID ventaId;
    private UUID metodoPagoId;
    private String metodoPagoNombre;
    private BigDecimal monto;
    private String referencia;

    public UUID getPagoId() {
        return pagoId;
    }

    public void setPagoId(UUID pagoId) {
        this.pagoId = pagoId;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }

    public UUID getMetodoPagoId() {
        return metodoPagoId;
    }

    public void setMetodoPagoId(UUID metodoPagoId) {
        this.metodoPagoId = metodoPagoId;
    }

    public String getMetodoPagoNombre() {
        return metodoPagoNombre;
    }

    public void setMetodoPagoNombre(String metodoPagoNombre) {
        this.metodoPagoNombre = metodoPagoNombre;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
}
