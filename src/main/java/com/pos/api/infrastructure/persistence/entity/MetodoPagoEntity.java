package com.pos.api.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code metodos_pago}.
 */
@Entity
@Table(name = "metodos_pago")
public class MetodoPagoEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID metodoPagoId;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "esta_activo", nullable = false)
    private Boolean estaActivo;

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
