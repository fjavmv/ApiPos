package com.pos.api.application.usecase;

import com.pos.api.domain.exception.MarcaDuplicadaException;
import com.pos.api.domain.exception.MarcaNoEncontradaException;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.port.IMarcaRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: actualizar una marca existente.
 */
@Service
public class ActualizarMarcaUseCase {
    private final IMarcaRepositoryPort repository;

    public ActualizarMarcaUseCase(IMarcaRepositoryPort repository) {
        this.repository = repository;
    }

    public Marca actualizar(UUID marcaId, Marca cambios) {
        Marca existente = repository.findById(marcaId)
                .orElseThrow(() -> new MarcaNoEncontradaException(marcaId));
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la marca es obligatorio.");
        }
        String nombre = cambios.getNombre().trim();
        if (repository.existsByNombreAndMarcaIdNot(nombre, marcaId)) {
            throw new MarcaDuplicadaException(nombre);
        }
        existente.setNombre(nombre);
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return repository.save(existente);
    }
}
