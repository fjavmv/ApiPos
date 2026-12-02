package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Forma de pago aceptada por el POS.
 */
public class MetodoPago extends BaseDomain {
    private UUID metodoPagoId;
    private String nombre;
    private Boolean estaActivo;

    public MetodoPago() {}

    public MetodoPago(String nombre) {
        this.nombre = nombre;
        this.estaActivo = true;
    }

    public UUID getMetodoPagoId() {
        return metodoPagoId;
    }

    public void setMetodoPagoId(UUID metodoPagoId) {
        this.metodoPagoId = metodoPagoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getEstaActivo() {
        return estaActivo;
    }

    public void setEstaActivo(Boolean estaActivo) {
        this.estaActivo = estaActivo;
    }
}
