package com.pos.api.domain.port;

import java.util.UUID;

/**
 * Puerto de salida para consultar la existencia de marcas.
 */
public interface IMarcaRepositoryPort {

    /** Indica si existe una marca con el id indicado. */
    boolean existsById(UUID marcaId);
}
