package com.pos.api.application.usecase;

import com.pos.api.domain.port.IRolRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar un rol mediante borrado lógico.
 */
@Service
public class EliminarRolUseCase {
    private final IRolRepositoryPort repository;

    public EliminarRolUseCase(IRolRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID rolId) {
        repository.eliminar(rolId);
    }
}
