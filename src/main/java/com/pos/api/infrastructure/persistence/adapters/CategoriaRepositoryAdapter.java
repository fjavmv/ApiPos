package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.port.ICategoriaRepositoryPort;
import com.pos.api.infrastructure.persistence.irepository.ICategoriaJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Adaptador de persistencia para las consultas de categorías.
 */
@Component
public class CategoriaRepositoryAdapter implements ICategoriaRepositoryPort {

    private final ICategoriaJpaRepository repository;

    public CategoriaRepositoryAdapter(ICategoriaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID categoriaId) {
        return repository.existsById(categoriaId);
    }
}
