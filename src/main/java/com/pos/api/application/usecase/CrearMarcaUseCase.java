package com.pos.api.application.usecase;

import com.pos.api.domain.exception.MarcaDuplicadaException;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.port.IMarcaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar una marca.
 * Valida el nombre, evita duplicados y deja la marca activa.
 */
@Service
public class CrearMarcaUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearMarcaUseCase.class);

    private final IMarcaRepositoryPort repository;

    public CrearMarcaUseCase(IMarcaRepositoryPort repository) {
        this.repository = repository;
    }

    public Marca execute(Marca marca) {
        if (marca.getNombre() == null || marca.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la marca es obligatorio.");
        }
        String nombre = marca.getNombre().trim();
        if (repository.existsByNombre(nombre)) {
            throw new MarcaDuplicadaException(nombre);
        }
        marca.setNombre(nombre);
        marca.setEstaActivo(true);
        log.info("Creando marca nombre='{}'", nombre);
        return repository.save(marca);
    }
}
