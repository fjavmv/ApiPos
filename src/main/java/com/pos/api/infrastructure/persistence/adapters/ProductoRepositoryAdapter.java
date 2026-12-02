package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import com.pos.api.infrastructure.persistence.irepository.IProductoJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.ProductoMapper;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private final EntityManager entityManager;

    public ProductoRepositoryAdapter(IProductoJpaRepository iProductoJpaRepository,
                                     ProductoMapper productoMapper,
                                     EntityManager entityManager) {
        this.iProductoJpaRepository = iProductoJpaRepository;
        this.productoMapper = productoMapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Producto> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<ProductoEntity> page = iProductoJpaRepository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Producto> contenido = page.getContent().stream()
                .map(productoMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    /**
     * Convierte el dominio a entidad, la guarda y devuelve el dominio resultante
     * con el id, la auditoría y las relaciones cargadas.
     *
     * <p>Se limpia el contexto de persistencia antes de releer para que el
     * {@code @EntityGraph} traiga los nombres de categoría, marca y proveedor;
     * de lo contrario Hibernate devuelve la misma instancia gestionada, cuyas
     * relaciones solo tienen el id.</p>
     */
    @Override
    @Transactional
    public Producto save(Producto producto) {
        ProductoEntity productoEntity = productoMapper.toEntity(producto);
        ProductoEntity productoEntitySaved = iProductoJpaRepository.saveAndFlush(productoEntity);
        entityManager.clear();
        return iProductoJpaRepository.findByProductoId(productoEntitySaved.getProductoId())
                .map(productoMapper::toDomain)
                .orElseGet(() -> productoMapper.toDomain(productoEntitySaved));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findByProductoId(UUID productoId) {
        return iProductoJpaRepository.findByProductoId(productoId)
                .map(productoMapper::toDomain);
    }

    /**
     * Recupera el producto con bloqueo pesimista para actualizar su stock dentro de una
     * transacción. El bloqueo se mantiene hasta que el caso de uso confirma o revierte.
     */
    @Override
    @Transactional
    public Optional<Producto> findByProductoIdParaActualizar(UUID productoId) {
        return iProductoJpaRepository.findByProductoIdParaActualizar(productoId)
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
                .orElseThrow(() -> new ProductoNoEncontradoException("No existe el producto con el id: " + productoId));
        productoEntity.setEstaActivo(false);
        productoEntity.setMostrarEnPos(false);
        iProductoJpaRepository.save(productoEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return iProductoJpaRepository.existsBySku(sku);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCodigoBarras(String codigoBarras) {
        return iProductoJpaRepository.existsByCodigoBarras(codigoBarras);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySkuAndProductoIdNot(String sku, UUID productoId) {
        return iProductoJpaRepository.existsBySkuAndProductoIdNot(sku, productoId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCodigoBarrasAndProductoIdNot(String codigoBarras, UUID productoId) {
        return iProductoJpaRepository.existsByCodigoBarrasAndProductoIdNot(codigoBarras, productoId);
    }

}
