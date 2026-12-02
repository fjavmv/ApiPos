package com.pos.api.application.usecase;

import com.pos.api.domain.port.IClienteRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar un cliente mediante borrado lógico.
 */
@Service
public class EliminarClienteUseCase {
    private final IClienteRepositoryPort repository;

    public EliminarClienteUseCase(IClienteRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID clienteId) {
        repository.eliminar(clienteId);
    }
}
