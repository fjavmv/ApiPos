package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de clientes.
 */
@Repository
public interface IClienteJpaRepository extends JpaRepository<ClienteEntity, UUID> {

    @Query("""
            SELECT c FROM ClienteEntity c
            WHERE (:incluirInactivos = TRUE OR c.estaActivo = TRUE)
              AND (:filtro = ''
                   OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(c.documento) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(c.email, '')) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(c.telefono, '')) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<ClienteEntity> buscar(@Param("filtro") String filtro,
                               @Param("incluirInactivos") boolean incluirInactivos,
                               Pageable pageable);

    Optional<ClienteEntity> findByDocumento(String documento);

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndClienteIdNot(String documento, UUID clienteId);
}
