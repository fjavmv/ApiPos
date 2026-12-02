package com.pos.api.application.usecase;

import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar un usuario mediante borrado lógico.
 */
@Service
public class EliminarUsuarioUseCase {
    private final IUsuarioRepositoryPort repository;

    public EliminarUsuarioUseCase(IUsuarioRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID usuarioId) {
        repository.eliminar(usuarioId);
    }
}
