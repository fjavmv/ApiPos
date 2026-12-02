package com.pos.api.application.usecase;

import com.pos.api.domain.exception.RolDuplicadoException;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.port.IRolRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar un rol.
 */
@Service
public class CrearRolUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearRolUseCase.class);

    private final IRolRepositoryPort repository;

    public CrearRolUseCase(IRolRepositoryPort repository) {
        this.repository = repository;
    }

    public Rol execute(Rol rol) {
        if (rol.getNombre() == null || rol.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del rol es obligatorio.");
        }
        String nombre = rol.getNombre().trim();
        if (repository.existsByNombre(nombre)) {
            throw new RolDuplicadoException(nombre);
        }
        rol.setNombre(nombre);
        rol.setEstaActivo(true);
        log.info("Creando rol nombre='{}'", nombre);
        return repository.save(rol);
    }
}
