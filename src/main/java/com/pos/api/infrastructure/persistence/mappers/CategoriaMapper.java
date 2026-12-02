package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Categoria;
import com.pos.api.infrastructure.persistence.entity.CategoriaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de categorías entre {@link Categoria} y {@link CategoriaEntity}.
 */
@Component
public class CategoriaMapper {

    /** Convierte la entidad en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Categoria toDomain(CategoriaEntity categoriaEntity) {
        if (categoriaEntity == null) {return null;}
        Categoria domain = new Categoria();
        domain.setCategoriaId(categoriaEntity.getCategoriaId());
        domain.setNombre(categoriaEntity.getNombre());
        domain.setEstaActivo(categoriaEntity.getEstaActivo());
        domain.setFechaAlta(categoriaEntity.getFechaAlta());
        domain.setUltimaActualizacion(categoriaEntity.getUltimaActualizacion());
        return domain;
    }
    /** Convierte el dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public CategoriaEntity toEntity(Categoria domain) {
        if (domain == null) {return null;}
        CategoriaEntity entity = new CategoriaEntity();
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setNombre(domain.getNombre());
        entity.setEstaActivo(domain.getEstaActivo());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setUltimaActualizacion(domain.getUltimaActualizacion());
        return entity;
    }


}
