package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.port.IProveedorRepositoryPort;
import com.pos.api.infrastructure.persistence.irepository.IProveedorJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Adaptador de persistencia para las consultas de proveedores.
 */
@Component
public class ProveedorRepositoryAdapter implements IProveedorRepositoryPort {

    private final IProveedorJpaRepository repository;

    public ProveedorRepositoryAdapter(IProveedorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID proveedorId) {
        return repository.existsById(proveedorId);
    }
}
