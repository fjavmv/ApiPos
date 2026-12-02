package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.MarcaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de marcas.
 */
@Repository
public interface IMarcaJpaRepository extends JpaRepository<MarcaEntity, UUID> {
}
