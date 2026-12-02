package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio Spring Data JPA de categorías.
 */
@Repository
public interface ICategoriaJpaRepository extends JpaRepository<CategoriaEntity, UUID> {
}
