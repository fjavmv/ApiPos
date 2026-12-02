package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.MovimientoStockEntity;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import com.pos.api.infrastructure.persistence.irepository.IMovimientoStockJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.MovimientoStockMapper;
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
 * Adaptador de persistencia que implementa el puerto de dominio del Kardex.
 */
@Component
public class MovimientoStockRepositoryAdapter implements IMovimientoStockRepositoryPort {

    private final IMovimientoStockJpaRepository repository;
    private final MovimientoStockMapper movimientoStockMapper;
    private final EntityManager entityManager;

    public MovimientoStockRepositoryAdapter(IMovimientoStockJpaRepository repository,
                                            MovimientoStockMapper movimientoStockMapper,
                                            EntityManager entityManager) {
        this.repository = repository;
        this.movimientoStockMapper = movimientoStockMapper;
        this.entityManager = entityManager;
    }

    /**
     * Guarda el movimiento y lo relee para devolver los datos del producto asociado.
     * El contexto se limpia antes de releer para que el {@code @EntityGraph} cargue
     * el nombre y el SKU del producto.
     */
    @Override
    @Transactional
    public MovimientoStock save(MovimientoStock movimiento) {
        ProductoEntity productoRef = entityManager.getReference(ProductoEntity.class, movimiento.getProductoId());
        MovimientoStockEntity guardado = repository.saveAndFlush(
                movimientoStockMapper.toEntity(movimiento, productoRef));
        entityManager.clear();
        return repository.findByMovimientoId(guardado.getMovimientoId())
                .map(movimientoStockMapper::toDomain)
                .orElseGet(() -> movimientoStockMapper.toDomain(guardado));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovimientoStock> findById(UUID movimientoId) {
        return repository.findByMovimientoId(movimientoId)
                .map(movimientoStockMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<MovimientoStock> buscar(UUID productoId,
                                          TipoMovimientoStock tipo,
                                          String filtro,
                                          int pagina,
                                          int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "fechaAlta"));
        Page<MovimientoStockEntity> page = repository.buscar(
                productoId,
                tipo,
                filtro == null ? "" : filtro,
                pageable);
        List<MovimientoStock> contenido = page.getContent().stream()
                .map(movimientoStockMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
