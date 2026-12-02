package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Proveedor;
import com.pos.api.infrastructure.persistence.entity.ProveedorEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de proveedores entre {@link Proveedor} y {@link ProveedorEntity}.
 */
@Component
public class ProveedorMapper {

    /** Convierte la entidad en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Proveedor toDomain(ProveedorEntity proveedorEntity) {
        if (proveedorEntity == null) {return null;}
        Proveedor domain = new Proveedor();
        domain.setProveedorId(proveedorEntity.getProveedorId());
        domain.setNombre(proveedorEntity.getNombre());
        domain.setDocumentoFiscal(proveedorEntity.getDocumentoFiscal());
        domain.setDireccion(proveedorEntity.getDireccion());
        domain.setTelefono(proveedorEntity.getTelefono());
        domain.setEmail(proveedorEntity.getEmail());
        domain.setContacto(proveedorEntity.getContacto());
        domain.setEstaActivo(proveedorEntity.getEstaActivo());
        domain.setFechaAlta(proveedorEntity.getFechaAlta());
        domain.setUltimaActualizacion(proveedorEntity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte el dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public ProveedorEntity toEntity(Proveedor proveedor) {
        if (proveedor == null) {return null;}
        ProveedorEntity entity = new ProveedorEntity();
        entity.setProveedorId(proveedor.getProveedorId());
        entity.setNombre(proveedor.getNombre());
        entity.setDocumentoFiscal(proveedor.getDocumentoFiscal());
        entity.setDireccion(proveedor.getDireccion());
        entity.setTelefono(proveedor.getTelefono());
        entity.setEmail(proveedor.getEmail());
        entity.setContacto(proveedor.getContacto());
        entity.setEstaActivo(proveedor.getEstaActivo());
        entity.setFechaAlta(proveedor.getFechaAlta());
        entity.setUltimaActualizacion(proveedor.getUltimaActualizacion());
        return entity;
    }
}
