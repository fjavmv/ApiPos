package com.pos.api.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code categorias}.
 * El UUID se genera al persistir y {@code nombre} es único por restricción de base de datos.
 */
@Entity
@Table(name = "categorias")
public class CategoriaEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID categoriaId;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "esta_activo", nullable = false)
    private Boolean estaActivo;

    public CategoriaEntity() {}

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
