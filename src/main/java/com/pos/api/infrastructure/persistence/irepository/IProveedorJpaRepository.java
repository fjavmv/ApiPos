package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.ProveedorEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de proveedores.
 */
@Repository
public interface IProveedorJpaRepository extends JpaRepository<ProveedorEntity, UUID> {

    @Query("""
            SELECT p FROM ProveedorEntity p
            WHERE (:incluirInactivos = TRUE OR p.estaActivo = TRUE)
              AND (:filtro = ''
                   OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(p.documentoFiscal, '')) LIKE LOWER(CONCAT('%', :filtro, '%'))
                   OR LOWER(COALESCE(p.email, '')) LIKE LOWER(CONCAT('%', :filtro, '%')))
            """)
    Page<ProveedorEntity> buscar(@Param("filtro") String filtro,
                                 @Param("incluirInactivos") boolean incluirInactivos,
                                 Pageable pageable);

    boolean existsByDocumentoFiscal(String documentoFiscal);

    boolean existsByDocumentoFiscalAndProveedorIdNot(String documentoFiscal, UUID proveedorId);
}
