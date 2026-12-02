package com.pos.api.domain.port;

import java.util.UUID;

/**
 * Puerto de salida para consultar la existencia de proveedores.
 */
public interface IProveedorRepositoryPort {

    /** Indica si existe un proveedor con el id indicado. */
    boolean existsById(UUID proveedorId);
}
