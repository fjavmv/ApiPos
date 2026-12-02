package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de productos.
 * Spring implementa los métodos derivados a partir de su nombre en tiempo de ejecución;
 * {@code @Repository} registra el bean y traduce las excepciones de persistencia.
 * {@code @EntityGraph} carga categoría, marca y proveedor para evitar consultas N+1 en los mappers.
 */
@Repository
public interface IProductoJpaRepository extends JpaRepository<ProductoEntity, UUID> {

    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    @Query("""
            SELECT p FROM ProductoEntity p
            WHERE (:incluirInactivos = TRUE OR p.estaActivo = TRUE)
              AND (:filtro = ''
                   OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(p.codigoBarras, '')) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<ProductoEntity> buscar(@Param("filtro") String filtro,
                                @Param("incluirInactivos") boolean incluirInactivos,
                                Pageable pageable);

    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    Optional<ProductoEntity> findByProductoId(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    @Query("SELECT p FROM ProductoEntity p WHERE p.productoId = :productoId")
    Optional<ProductoEntity> findByProductoIdParaActualizar(@Param("productoId") UUID productoId);

    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    Optional<ProductoEntity> findBySku(String sku);

    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    Optional<ProductoEntity> findByCodigoBarras(String codigoBarras);

    @EntityGraph(attributePaths = {"categoria", "marca", "proveedor"})
    Optional<ProductoEntity> findByNombre(String nombre);

    boolean existsBySku(String sku);
    boolean existsByCodigoBarras(String codigoBarras);
    boolean existsBySkuAndProductoIdNot(String  sku, UUID productoId);
    boolean existsByCodigoBarrasAndProductoIdNot(String codigoBarras, UUID productoId);

    @Query("""
            SELECT p FROM ProductoEntity p
            WHERE p.estaActivo = TRUE
              AND p.stockActual <= p.stockMinimo
            ORDER BY p.stockActual ASC, p.nombre ASC
            """)
    List<ProductoEntity> buscarStockBajo();

}
