package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Rol;
import com.pos.api.infrastructure.persistence.entity.RolEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de roles.
 */
@Component
public class RolMapper {

    /** Convierte una entidad JPA en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Rol toDomain(RolEntity entity) {
        if (entity == null) {
            return null;
        }
        Rol domain = new Rol();
        domain.setRolId(entity.getRolId());
        domain.setNombre(entity.getNombre());
        domain.setEstaActivo(entity.getEstaActivo());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte un modelo de dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public RolEntity toEntity(Rol domain) {
        if (domain == null) {
            return null;
        }
        RolEntity entity = new RolEntity();
        entity.setRolId(domain.getRolId());
        entity.setNombre(domain.getNombre());
        entity.setEstaActivo(domain.getEstaActivo());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setUltimaActualizacion(domain.getUltimaActualizacion());
        return entity;
    }
}
