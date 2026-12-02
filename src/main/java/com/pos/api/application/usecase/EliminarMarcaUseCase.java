package com.pos.api.application.usecase;

import com.pos.api.domain.port.IMarcaRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar una marca mediante borrado lógico.
 */
@Service
public class EliminarMarcaUseCase {
    private final IMarcaRepositoryPort repository;

    public EliminarMarcaUseCase(IMarcaRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID marcaId) {
        repository.eliminar(marcaId);
    }
}
