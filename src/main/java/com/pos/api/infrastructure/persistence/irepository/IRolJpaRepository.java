package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.RolEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de roles.
 */
@Repository
public interface IRolJpaRepository extends JpaRepository<RolEntity, UUID> {

    @Query("""
            SELECT r FROM RolEntity r
            WHERE (:incluirInactivos = TRUE OR r.estaActivo = TRUE)
              AND (:filtro = '' OR LOWER(r.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<RolEntity> buscar(@Param("filtro") String filtro,
                           @Param("incluirInactivos") boolean incluirInactivos,
                           Pageable pageable);

    Optional<RolEntity> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndRolIdNot(String nombre, UUID rolId);
}
