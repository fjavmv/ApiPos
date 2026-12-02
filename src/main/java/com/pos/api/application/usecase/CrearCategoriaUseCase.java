package com.pos.api.application.usecase;

import com.pos.api.domain.exception.CategoriaDuplicadaException;
import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.port.ICategoriaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar una categoría.
 * Valida el nombre, evita duplicados y deja la categoría activa.
 */
@Service
public class CrearCategoriaUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearCategoriaUseCase.class);

    private final ICategoriaRepositoryPort repository;

    public CrearCategoriaUseCase(ICategoriaRepositoryPort repository) {
        this.repository = repository;
    }

    public Categoria execute(Categoria categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        String nombre = categoria.getNombre().trim();
        if (repository.existsByNombre(nombre)) {
            throw new CategoriaDuplicadaException(nombre);
        }
        categoria.setNombre(nombre);
        categoria.setEstaActivo(true);
        log.info("Creando categoría nombre='{}'", nombre);
        return repository.save(categoria);
    }
}
