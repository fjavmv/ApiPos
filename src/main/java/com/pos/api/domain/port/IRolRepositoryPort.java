package com.pos.api.domain.port;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Rol;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de roles.
 */
public interface IRolRepositoryPort {

    /** Busca roles de forma paginada, opcionalmente incluyendo los inactivos. */
    Pagina<Rol> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda un rol nuevo o actualiza uno existente. */
    Rol save(Rol rol);

    /** Busca un rol por su identificador. */
    Optional<Rol> findById(UUID rolId);

    /** Busca un rol por su nombre exacto. */
    Optional<Rol> findByNombre(String nombre);

    /** Aplica borrado lógico al rol indicado. */
    void eliminar(UUID rolId);

    /** Indica si existe un rol con el id indicado. */
    boolean existsById(UUID rolId);

    /** Indica si el nombre ya está registrado. */
    boolean existsByNombre(String nombre);

    /** Indica si otro rol distinto del indicado ya usa el nombre. */
    boolean existsByNombreAndRolIdNot(String nombre, UUID rolId);
}
