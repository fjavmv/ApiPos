package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Usuario;
import com.pos.api.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de usuarios.
 * Delega la relación con el rol en {@link RolMapper}.
 */
@Component
public class UsuarioMapper {

    private final RolMapper rolMapper;

    public UsuarioMapper(RolMapper rolMapper) {
        this.rolMapper = rolMapper;
    }

    /** Convierte una entidad JPA en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Usuario toDomain(UsuarioEntity entity) {
        if (entity == null) {
            return null;
        }
        Usuario domain = new Usuario();
        domain.setUsuarioId(entity.getUsuarioId());
        domain.setNombre(entity.getNombre());
        domain.setEmail(entity.getEmail());
        domain.setPasswordHash(entity.getPasswordHash());
        domain.setPin(entity.getPin());
        domain.setRol(rolMapper.toDomain(entity.getRol()));
        domain.setEstaActivo(entity.getEstaActivo());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte un modelo de dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public UsuarioEntity toEntity(Usuario domain) {
        if (domain == null) {
            return null;
        }
        UsuarioEntity entity = new UsuarioEntity();
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setNombre(domain.getNombre());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setPin(domain.getPin());
        entity.setRol(rolMapper.toEntity(domain.getRol()));
        entity.setEstaActivo(domain.getEstaActivo());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setUltimaActualizacion(domain.getUltimaActualizacion());
        return entity;
    }
}
