package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.ProveedorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de proveedores.
 */
@Repository
public interface IProveedorJpaRepository extends JpaRepository<ProveedorEntity, UUID> {
}
