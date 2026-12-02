package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Rol de seguridad asignado a los usuarios del POS.
 */
public class Rol extends BaseDomain {
    private UUID rolId;
    private String nombre;
    private Boolean estaActivo;

    public UUID getRolId() {
        return rolId;
    }

    public void setRolId(UUID rolId) {
        this.rolId = rolId;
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
