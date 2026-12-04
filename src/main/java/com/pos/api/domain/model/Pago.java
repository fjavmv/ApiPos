package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/**
 * Pago aplicado a una venta. Varios pagos permiten tickets con pago mixto.
 *
 * <p>El {@code monto} es el importe que se aplica a la venta. En efectivo,
 * {@code montoRecibido} es el billete entregado por el cliente y
 * {@code cambioEntregado} es la diferencia que se le devuelve.</p>
 */
public class Pago extends BaseDomain {
    private UUID pagoId;
    private UUID ventaId;
    private UUID metodoPagoId;
    private String metodoPagoNombre;
    private BigDecimal monto;
    private BigDecimal montoRecibido;
    private BigDecimal cambioEntregado;
    private String referencia;

    /**
     * Registra un pago en efectivo y calcula el cambio.
     * Si {@code montoRecibido} es nulo se asume que el cliente pagó el monto exacto.
     *
     * @throws IllegalArgumentException si el monto es nulo o el efectivo recibido es menor al pago
     */
    public void registrarPagoEfectivo(BigDecimal montoRecibido) {
        if (monto == null) {
            throw new IllegalArgumentException("El monto del pago es obligatorio.");
        }
        BigDecimal recibido = montoRecibido == null ? monto : montoRecibido;
        if (recibido.compareTo(monto) < 0) {
            throw new IllegalArgumentException(
                    "El monto recibido no puede ser menor al monto del pago.");
        }
        this.montoRecibido = recibido.setScale(2, RoundingMode.HALF_UP);
        this.cambioEntregado = this.montoRecibido
                .subtract(monto)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Registra un pago que no genera cambio (tarjeta, transferencia, etc.).
     * El monto recibido queda nulo y el cambio en cero.
     */
    public void registrarPagoSinCambio(String referenciaPago) {
        if (monto == null) {
            throw new IllegalArgumentException("El monto del pago es obligatorio.");
        }
        this.montoRecibido = null;
        this.cambioEntregado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.referencia = referenciaPago == null ? null : referenciaPago.trim();
    }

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

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getCambioEntregado() {
        return cambioEntregado;
    }

    public void setCambioEntregado(BigDecimal cambioEntregado) {
        this.cambioEntregado = cambioEntregado;
    }
}
