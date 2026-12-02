package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.MarcaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de marcas.
 */
@Repository
public interface IMarcaJpaRepository extends JpaRepository<MarcaEntity, UUID> {

    @Query("""
            SELECT m FROM MarcaEntity m
            WHERE (:incluirInactivos = TRUE OR m.estaActivo = TRUE)
              AND (:filtro = '' OR LOWER(m.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<MarcaEntity> buscar(@Param("filtro") String filtro,
                             @Param("incluirInactivos") boolean incluirInactivos,
                             Pageable pageable);

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndMarcaIdNot(String nombre, UUID marcaId);
}
