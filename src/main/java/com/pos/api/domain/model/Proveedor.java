package com.pos.api.domain.model;

import java.util.UUID;

/**
 * Modelo de dominio de un proveedor de productos.
 */
public class Proveedor extends BaseDomain{
    private UUID proveedorId;
    private String nombre;
    private String documentoFiscal;
    private String direccion;
    private String telefono;
    private String email;
    private String contacto;
    private Boolean estaActivo;

    public Proveedor() {}

    /** Crea un proveedor activo a partir de su nombre. */
    public Proveedor(String nombre) {
        this.nombre = nombre;
        this.estaActivo = true;
    }

    // Getters y Setters

    public UUID getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(UUID proveedorId) {
        this.proveedorId = proveedorId;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDocumentoFiscal() { return documentoFiscal; }
    public void setDocumentoFiscal(String documentoFiscal) { this.documentoFiscal = documentoFiscal; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public Boolean getEstaActivo() { return estaActivo; }
    public void setEstaActivo(Boolean estaActivo) { this.estaActivo = estaActivo; }
}
