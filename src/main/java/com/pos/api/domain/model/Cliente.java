package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Modelo de dominio de un cliente del POS.
 * El documento fiscal es obligatorio y único; los datos de contacto son opcionales.
 */
public class Cliente extends BaseDomain {
    private UUID clienteId;
    private String documento;
    private String nombre;
    private String direccion;
    private String telefono;
    private String email;
    private Boolean estaActivo;

    public Cliente() {}

    /** Crea un cliente activo a partir de su documento y nombre. */
    public Cliente(String documento, String nombre) {
        this.documento = documento;
        this.nombre = nombre;
        this.estaActivo = true;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public Boolean getEstaActivo() {
        return estaActivo;
    }

    public void setEstaActivo(Boolean estaActivo) {
        this.estaActivo = estaActivo;
    }
}
