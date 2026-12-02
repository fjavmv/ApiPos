package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de usuarios.
 * {@code @EntityGraph} carga el rol para evitar consultas N+1 en los mappers.
 */
@Repository
public interface IUsuarioJpaRepository extends JpaRepository<UsuarioEntity, UUID> {

    @EntityGraph(attributePaths = {"rol"})
    @Query("""
            SELECT u FROM UsuarioEntity u
            WHERE (:incluirInactivos = TRUE OR u.estaActivo = TRUE)
              AND (:filtro = ''
                   OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<UsuarioEntity> buscar(@Param("filtro") String filtro,
                               @Param("incluirInactivos") boolean incluirInactivos,
                               Pageable pageable);

    @EntityGraph(attributePaths = {"rol"})
    Optional<UsuarioEntity> findByUsuarioId(UUID usuarioId);

    @EntityGraph(attributePaths = {"rol"})
    Optional<UsuarioEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUsuarioIdNot(String email, UUID usuarioId);
}
