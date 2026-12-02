package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.infrastructure.persistence.entity.MovimientoStockEntity;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia del Kardex: convierte entre el modelo de dominio y la entidad JPA.
 */
@Component
public class MovimientoStockMapper {

    /** Convierte una entidad JPA en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public MovimientoStock toDomain(MovimientoStockEntity entity) {
        if (entity == null) {
            return null;
        }
        MovimientoStock domain = new MovimientoStock();
        domain.setMovimientoId(entity.getMovimientoId());
        if (entity.getProducto() != null) {
            domain.setProductoId(entity.getProducto().getProductoId());
            domain.setProductoNombre(entity.getProducto().getNombre());
            domain.setProductoSku(entity.getProducto().getSku());
        }
        domain.setTipo(entity.getTipo());
        domain.setCantidad(entity.getCantidad());
        domain.setMotivo(entity.getMotivo());
        domain.setUsuarioId(entity.getUsuarioId());
        domain.setVentaId(entity.getVentaId());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /**
     * Convierte un modelo de dominio en entidad JPA.
     *
     * @param domain      movimiento a persistir
     * @param productoRef referencia gestionada al producto
     * @return entidad lista para guardar, o {@code null} si el dominio es nulo
     */
    public MovimientoStockEntity toEntity(MovimientoStock domain, ProductoEntity productoRef) {
        if (domain == null) {
            return null;
        }
        MovimientoStockEntity entity = new MovimientoStockEntity();
        entity.setMovimientoId(domain.getMovimientoId());
        entity.setProducto(productoRef);
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setTipo(domain.getTipo());
        entity.setCantidad(domain.getCantidad());
        entity.setMotivo(domain.getMotivo());
        entity.setVentaId(domain.getVentaId());
        return entity;
    }
}
