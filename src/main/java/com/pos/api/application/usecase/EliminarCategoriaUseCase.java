package com.pos.api.application.usecase;

import com.pos.api.domain.port.ICategoriaRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar una categoría mediante borrado lógico.
 */
@Service
public class EliminarCategoriaUseCase {
    private final ICategoriaRepositoryPort repository;

    public EliminarCategoriaUseCase(ICategoriaRepositoryPort repository) {
        this.repository = repository;
    }

    public void eliminar(UUID categoriaId) {
        repository.eliminar(categoriaId);
    }
}
