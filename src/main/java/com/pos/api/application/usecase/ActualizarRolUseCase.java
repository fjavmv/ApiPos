package com.pos.api.application.usecase;

import com.pos.api.domain.exception.RolDuplicadoException;
import com.pos.api.domain.exception.RolNoEncontradoException;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.port.IRolRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: actualizar un rol existente.
 */
@Service
public class ActualizarRolUseCase {
    private final IRolRepositoryPort repository;

    public ActualizarRolUseCase(IRolRepositoryPort repository) {
        this.repository = repository;
    }

    public Rol actualizar(UUID rolId, Rol cambios) {
        Rol existente = repository.findById(rolId)
                .orElseThrow(() -> new RolNoEncontradoException(rolId));
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del rol es obligatorio.");
        }
        String nombre = cambios.getNombre().trim();
        if (repository.existsByNombreAndRolIdNot(nombre, rolId)) {
            throw new RolDuplicadoException(nombre);
        }
        existente.setNombre(nombre);
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return repository.save(existente);
    }
}
