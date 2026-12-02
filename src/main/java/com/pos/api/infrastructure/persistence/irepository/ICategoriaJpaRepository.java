package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.CategoriaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de categorías.
 */
@Repository
public interface ICategoriaJpaRepository extends JpaRepository<CategoriaEntity, UUID> {

    @Query("""
            SELECT c FROM CategoriaEntity c
            WHERE (:incluirInactivos = TRUE OR c.estaActivo = TRUE)
              AND (:filtro = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<CategoriaEntity> buscar(@Param("filtro") String filtro,
                                 @Param("incluirInactivos") boolean incluirInactivos,
                                 Pageable pageable);

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndCategoriaIdNot(String nombre, UUID categoriaId);
}
