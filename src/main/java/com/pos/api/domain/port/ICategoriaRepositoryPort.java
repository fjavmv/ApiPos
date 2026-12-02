package com.pos.api.domain.port;

import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Pagina;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de categorías.
 */
public interface ICategoriaRepositoryPort {

    /** Busca categorías de forma paginada, opcionalmente incluyendo las inactivas. */
    Pagina<Categoria> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda una categoría nueva o actualiza una existente. */
    Categoria save(Categoria categoria);

    /** Busca una categoría por su identificador. */
    Optional<Categoria> findById(UUID categoriaId);

    /** Aplica borrado lógico a la categoría indicada. */
    void eliminar(UUID categoriaId);

    /** Indica si existe una categoría con el id indicado. */
    boolean existsById(UUID categoriaId);

    /** Indica si el nombre ya está registrado. */
    boolean existsByNombre(String nombre);

    /** Indica si otra categoría distinta de la indicada ya usa el nombre. */
    boolean existsByNombreAndCategoriaIdNot(String nombre, UUID categoriaId);
}
