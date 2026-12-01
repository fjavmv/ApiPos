package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de productos.
 * Spring implementa los métodos derivados a partir de su nombre en tiempo de ejecución;
 * {@code @Repository} registra el bean y traduce las excepciones de persistencia.
 */
@Repository
public interface IProductoJpaRepository extends JpaRepository<ProductoEntity, UUID> {
    Optional<ProductoEntity> findByProductoId(UUID id);
    Optional<ProductoEntity> findBySku(String sku);
    Optional<ProductoEntity> findByCodigoBarras(String codigoBarras);
    Optional<ProductoEntity> findByNombre(String nombre);

    boolean existsBySku(String sku);
    boolean existsByCodigoBarras(String codigoBarras);
    boolean existsBySkuAndProductoIdNot(String  sku, UUID productoId);
    boolean existsByCodigoBarrasAndProductoIdNot(String codigoBarras, UUID productoId);



}
