package com.pos.api.domain.port;

import java.util.UUID;

/**
 * Puerto de salida para consultar la existencia de categorías.
 */
public interface ICategoriaRepositoryPort {

    /** Indica si existe una categoría con el id indicado. */
    boolean existsById(UUID categoriaId);
}
