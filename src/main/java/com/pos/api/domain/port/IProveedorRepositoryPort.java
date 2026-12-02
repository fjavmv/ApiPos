package com.pos.api.domain.port;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Proveedor;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de proveedores.
 */
public interface IProveedorRepositoryPort {

    /** Busca proveedores de forma paginada, opcionalmente incluyendo los inactivos. */
    Pagina<Proveedor> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda un proveedor nuevo o actualiza uno existente. */
    Proveedor save(Proveedor proveedor);

    /** Busca un proveedor por su identificador. */
    Optional<Proveedor> findById(UUID proveedorId);

    /** Aplica borrado lógico al proveedor indicado. */
    void eliminar(UUID proveedorId);

    /** Indica si existe un proveedor con el id indicado. */
    boolean existsById(UUID proveedorId);

    /** Indica si el documento fiscal ya está registrado. */
    boolean existsByDocumentoFiscal(String documentoFiscal);

    /** Indica si otro proveedor distinto del indicado ya usa el documento fiscal. */
    boolean existsByDocumentoFiscalAndProveedorIdNot(String documentoFiscal, UUID proveedorId);
}
