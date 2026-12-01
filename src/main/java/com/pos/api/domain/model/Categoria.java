package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Modelo de dominio de una categoría de productos.
 */
public class Categoria extends BaseDomain {
    private UUID categoriaId;
    private String nombre;
    private Boolean estaActivo;

    // Constructor vacío
    public Categoria() {}

    /** Crea una categoría activa a partir de su nombre. */
    public Categoria(String nombre) {
        this.nombre = nombre;
        this.estaActivo = true;
    }

    // Getters y Setters

    public UUID getCategoriaId() {
        return categoriaId;
    }
    public void setCategoriaId(UUID categoriaId) {
        this.categoriaId = categoriaId;
    }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Boolean getEstaActivo() { return estaActivo; }
    public void setEstaActivo(Boolean estaActivo) { this.estaActivo = estaActivo; }
}
