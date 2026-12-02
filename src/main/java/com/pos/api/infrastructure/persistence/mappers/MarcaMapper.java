package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Marca;
import com.pos.api.infrastructure.persistence.entity.MarcaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de marcas entre {@link Marca} y {@link MarcaEntity}.
 */
@Component
public class MarcaMapper {

    /** Convierte la entidad en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Marca toDomain(MarcaEntity marcaEntity) {
        if(marcaEntity == null) return null;
        Marca marca = new Marca();
        marca.setMarcaId(marcaEntity.getMarcaId());
        marca.setNombre(marcaEntity.getNombre());
        marca.setEstaActivo(marcaEntity.getEstaActivo());
        marca.setFechaAlta(marcaEntity.getFechaAlta());
        marca.setUltimaActualizacion(marcaEntity.getUltimaActualizacion());
        return marca;
    }

    /** Convierte el dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public MarcaEntity toEntity(Marca marca) {
        if(marca == null) return null;
        MarcaEntity marcaEntity = new MarcaEntity();
        marcaEntity.setMarcaId(marca.getMarcaId());
        marcaEntity.setNombre(marca.getNombre());
        marcaEntity.setEstaActivo(marca.getEstaActivo());
        marcaEntity.setFechaAlta(marca.getFechaAlta());
        marcaEntity.setUltimaActualizacion(marca.getUltimaActualizacion());
        return marcaEntity;
    }
}
