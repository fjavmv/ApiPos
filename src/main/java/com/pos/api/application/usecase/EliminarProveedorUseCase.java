package com.pos.api.application.usecase;

import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar un proveedor mediante borrado lógico.
 */
@Service
public class EliminarProveedorUseCase {
    private final IProveedorRepositoryPort repository;

    public EliminarProveedorUseCase(IProveedorRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID proveedorId) {
        repository.eliminar(proveedorId);
    }
}
