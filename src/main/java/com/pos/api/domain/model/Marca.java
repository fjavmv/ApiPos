package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Modelo de dominio de una marca de productos.
 */
public class Marca extends BaseDomain{
    private UUID marcaId;
    private String nombre;
    private Boolean estaActivo;

    public Marca() {}

    /** Crea una marca activa a partir de su nombre. */
    public Marca(String nombre) {
        this.nombre = nombre;
        this.estaActivo = true;
    }

    // Getters y Setters

    public UUID getMarcaId() {
        return marcaId;
    }

    public void setMarcaId(UUID marcaId) {
        this.marcaId = marcaId;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Boolean getEstaActivo() { return estaActivo; }
    public void setEstaActivo(Boolean estaActivo) { this.estaActivo = estaActivo; }

}
