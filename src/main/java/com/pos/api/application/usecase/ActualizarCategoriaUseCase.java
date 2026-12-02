package com.pos.api.application.usecase;

import com.pos.api.domain.exception.CategoriaDuplicadaException;
import com.pos.api.domain.exception.CategoriaNoEncontradaException;
import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.port.ICategoriaRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: actualizar una categoría existente.
 */
@Service
public class ActualizarCategoriaUseCase {
    private final ICategoriaRepositoryPort repository;

    public ActualizarCategoriaUseCase(ICategoriaRepositoryPort repository) {
        this.repository = repository;
    }

    public Categoria actualizar(UUID categoriaId, Categoria cambios) {
        Categoria existente = repository.findById(categoriaId)
                .orElseThrow(() -> new CategoriaNoEncontradaException(categoriaId));
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        String nombre = cambios.getNombre().trim();
        if (repository.existsByNombreAndCategoriaIdNot(nombre, categoriaId)) {
            throw new CategoriaDuplicadaException(nombre);
        }
        existente.setNombre(nombre);
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return repository.save(existente);
    }
}
