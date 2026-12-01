package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import com.pos.api.infrastructure.persistence.irepository.IProductoJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.ProductoMapper;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa el puerto de dominio de productos.
 * Traduce entre {@link Producto} y {@link ProductoEntity} con {@link ProductoMapper}
 * y delimita cada operación con transacciones de Spring.
 */
@Component
public class ProductoRepositoryAdapter implements IProductoDomainRepositoryPort {
    private final IProductoJpaRepository iProductoJpaRepository;
    private final ProductoMapper productoMapper;

    public ProductoRepositoryAdapter(IProductoJpaRepository iProductoJpaRepository, ProductoMapper productoMapper) {
        this.iProductoJpaRepository = iProductoJpaRepository;
        this.productoMapper = productoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findAll() {
        return iProductoJpaRepository.findAll().stream()
                .map(productoMapper::toDomain)
                .toList();
    }

    /**
     * Convierte el dominio a entidad, la guarda y devuelve el dominio resultante
     * con el id y la auditoría generados por JPA.
     */
    @Override
    @Transactional
    public Producto save(Producto producto) {
        ProductoEntity productoEntity = productoMapper.toEntity(producto);
        ProductoEntity productoEntitySaved = iProductoJpaRepository.save(productoEntity);
        return productoMapper.toDomain(productoEntitySaved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findByProductoId(UUID productoId) {
        return iProductoJpaRepository.findByProductoId(productoId)
                .map(productoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findBySku(String sku) {
        return iProductoJpaRepository.findBySku(sku)
                .map(productoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findByCodigoBarras(String codigoBarras) {
        return iProductoJpaRepository.findByCodigoBarras(codigoBarras)
                .map(productoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findByNombre(String nombre) {
        return iProductoJpaRepository.findByNombre(nombre)
                .map(productoMapper::toDomain);
    }

    /**
     * Aplica borrado lógico: desactiva el producto y lo oculta del POS.
     *
     * @throws ProductoNoEncontradoException si el producto no existe
     */
    @Override
    @Transactional
    public void eliminarProducto(UUID productoId) {
        ProductoEntity productoEntity = iProductoJpaRepository.findByProductoId(productoId)
                .orElseThrow(()->new ProductoNoEncontradoException("El producto no existe" + productoId));
        productoEntity.setEstaActivo(false);
        productoEntity.setMostrarEnPos(false);
        iProductoJpaRepository.save(productoEntity);
    }

    @Override
    @Transactional
    public boolean existsBySku(String sku) {
        return iProductoJpaRepository.existsBySku(sku);
    }

    @Override
    public boolean existsByCodigoBarras(String codigoBarras) {
        return iProductoJpaRepository.existsByCodigoBarras(codigoBarras);
    }

    @Override
    public boolean existsBySkuAndProductoIdNot(String sku, UUID productoId) {
        return iProductoJpaRepository.existsBySkuAndProductoIdNot(sku, productoId);
    }

    @Override
    public boolean existsByCodigoBarrasAndProductoIdNot(String codigoBarras, UUID productoId) {
        return iProductoJpaRepository.existsByCodigoBarrasAndProductoIdNot(codigoBarras, productoId);
    }

}
