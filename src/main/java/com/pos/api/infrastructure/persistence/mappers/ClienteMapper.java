package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Cliente;
import com.pos.api.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de clientes entre {@link Cliente} y {@link ClienteEntity}.
 */
@Component
public class ClienteMapper {

    /** Convierte la entidad en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Cliente toDomain(ClienteEntity entity) {
        if (entity == null) {
            return null;
        }
        Cliente domain = new Cliente();
        domain.setClienteId(entity.getClienteId());
        domain.setDocumento(entity.getDocumento());
        domain.setNombre(entity.getNombre());
        domain.setDireccion(entity.getDireccion());
        domain.setTelefono(entity.getTelefono());
        domain.setEmail(entity.getEmail());
        domain.setEstaActivo(entity.getEstaActivo());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte el dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public ClienteEntity toEntity(Cliente domain) {
        if (domain == null) {
            return null;
        }
        ClienteEntity entity = new ClienteEntity();
        entity.setClienteId(domain.getClienteId());
        entity.setDocumento(domain.getDocumento());
        entity.setNombre(domain.getNombre());
        entity.setDireccion(domain.getDireccion());
        entity.setTelefono(domain.getTelefono());
        entity.setEmail(domain.getEmail());
        entity.setEstaActivo(domain.getEstaActivo());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setUltimaActualizacion(domain.getUltimaActualizacion());
        return entity;
    }
}
