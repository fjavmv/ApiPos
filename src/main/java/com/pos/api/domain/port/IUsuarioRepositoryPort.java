package com.pos.api.domain.port;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Usuario;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de usuarios.
 */
public interface IUsuarioRepositoryPort {

    /** Busca usuarios de forma paginada, opcionalmente incluyendo los inactivos. */
    Pagina<Usuario> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda un usuario nuevo o actualiza uno existente. */
    Usuario save(Usuario usuario);

    /** Busca un usuario por su identificador. */
    Optional<Usuario> findById(UUID usuarioId);

    /** Busca un usuario por su email normalizado. */
    Optional<Usuario> findByEmail(String email);

    /** Aplica borrado lógico al usuario indicado. */
    void eliminar(UUID usuarioId);

    /** Indica si el email ya está registrado. */
    boolean existsByEmail(String email);

    /** Indica si otro usuario distinto del indicado ya usa el email. */
    boolean existsByEmailAndUsuarioIdNot(String email, UUID usuarioId);
}
