package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.port.IMarcaRepositoryPort;
import com.pos.api.infrastructure.persistence.irepository.IMarcaJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Adaptador de persistencia para las consultas de marcas.
 */
@Component
public class MarcaRepositoryAdapter implements IMarcaRepositoryPort {

    private final IMarcaJpaRepository repository;

    public MarcaRepositoryAdapter(IMarcaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID marcaId) {
        return repository.existsById(marcaId);
    }
}
