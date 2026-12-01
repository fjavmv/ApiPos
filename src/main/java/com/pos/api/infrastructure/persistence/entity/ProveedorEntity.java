package com.pos.api.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code proveedores}.
 * Los datos de contacto son opcionales; {@code nombre} y {@code estaActivo} son obligatorios.
 */
@Entity
@Table(name = "proveedores")
public class ProveedorEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID   proveedorId;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(name = "documento_fiscal", length = 50)
    private String documentoFiscal;
    @Column(length = 255)
    private String direccion;
    @Column(length = 30)
    private String telefono;
    @Column(length = 150)
    private String email;
    @Column(length = 150)
    private String contacto;
    @Column(name = "esta_activo", nullable = false)
    private Boolean estaActivo;

    public UUID getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(UUID proveedorId) {
        this.proveedorId = proveedorId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumentoFiscal() {
        return documentoFiscal;
    }

    public void setDocumentoFiscal(String documentoFiscal) {
        this.documentoFiscal = documentoFiscal;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public Boolean getEstaActivo() {
        return estaActivo;
    }

    public void setEstaActivo(Boolean estaActivo) {
        this.estaActivo = estaActivo;
    }
}
