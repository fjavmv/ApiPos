package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.Producto;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import jakarta.persistence.GeneratedValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Mapper de persistencia de productos: convierte entre el modelo de dominio y la entidad JPA.
 * Delega las relaciones en los mappers de categoría, marca y proveedor.
 */
@Component
public class ProductoMapper{
    private static final Logger log = LoggerFactory.getLogger(ProductoMapper.class);
    private final CategoriaMapper categoriaMapper;
    private final ProveedorMapper proveedorMapper;
    private final MarcaMapper marcaMapper;

    public ProductoMapper(CategoriaMapper categoriaMapper, MarcaMapper marcaMapper, ProveedorMapper proveedorMapper) {
        this.categoriaMapper = categoriaMapper;
        this.marcaMapper = marcaMapper;
        this.proveedorMapper = proveedorMapper;
    }

    /** Convierte una entidad JPA en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public Producto toDomain(ProductoEntity productoEntity) {
        if (productoEntity == null) return null;
        Producto domain = new Producto();
        domain.setProductoId(productoEntity.getProductoId());
        domain.setSku(productoEntity.getSku());
        domain.setCodigoBarras(productoEntity.getCodigoBarras());
        domain.setNombre(productoEntity.getNombre());
        domain.setDescripcion(productoEntity.getDescripcion());
        domain.setPresentacion(productoEntity.getPresentacion());
        domain.setPrecioCompra(productoEntity.getPrecioCompra());
        domain.setPrecioVenta(productoEntity.getPrecioVenta());
        domain.setTasaImpuesto(productoEntity.getTasaImpuesto());
        domain.setStockActual(productoEntity.getStockActual());
        domain.setStockMinimo(productoEntity.getStockMinimo());
        domain.setDescuentoPorcentaje(productoEntity.getDescuentoPorcentaje());
        domain.setMostrarEnPos(productoEntity.getMostrarEnPos());
        domain.setEstaActivo(productoEntity.getEstaActivo());
        domain.setCategoria(categoriaMapper.toDomain(productoEntity.getCategoria()));
        domain.setMarca(marcaMapper.toDomain(productoEntity.getMarca()));
        domain.setProveedor(proveedorMapper.toDomain(productoEntity.getProveedor()));
        domain.setFechaAlta(productoEntity.getFechaAlta());
        domain.setUltimaActualizacion(productoEntity.getUltimaActualizacion());
        return domain;

    }

    /** Convierte un modelo de dominio en entidad JPA; devuelve {@code null} si el dominio es nulo. */
    public ProductoEntity toEntity(Producto domain) {
        if (domain == null) return null;
        ProductoEntity entity = new ProductoEntity();
        entity.setProductoId(domain.getProductoId());
        entity.setSku(domain.getSku());
        entity.setCodigoBarras(domain.getCodigoBarras());
        entity.setNombre(domain.getNombre());
        entity.setDescripcion(domain.getDescripcion());
        entity.setPresentacion(domain.getPresentacion());
        entity.setPrecioCompra(domain.getPrecioCompra());
        entity.setPrecioVenta(domain.getPrecioVenta());
        entity.setTasaImpuesto(domain.getTasaImpuesto());
        entity.setStockActual(domain.getStockActual());
        entity.setStockMinimo(domain.getStockMinimo());
        entity.setDescuentoPorcentaje(domain.getDescuentoPorcentaje());
        entity.setMostrarEnPos(domain.getMostrarEnPos());
        entity.setEstaActivo(domain.getEstaActivo());
        entity.setCategoria(categoriaMapper.toEntity(domain.getCategoria()));
        entity.setMarca(marcaMapper.toEntity(domain.getMarca()));
        entity.setProveedor(proveedorMapper.toEntity(domain.getProveedor()));
        return entity;
    }


}
