package com.pos.api.domain.port;

import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.model.Pagina;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de clientes.
 */
public interface IClienteRepositoryPort {

    /** Busca clientes de forma paginada, opcionalmente incluyendo los inactivos. */
    Pagina<Cliente> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda un cliente nuevo o actualiza uno existente. */
    Cliente save(Cliente cliente);

    /** Busca un cliente por su identificador. */
    Optional<Cliente> findById(UUID clienteId);

    /** Busca un cliente por su documento exacto. */
    Optional<Cliente> findByDocumento(String documento);

    /** Aplica borrado lógico al cliente indicado. */
    void eliminar(UUID clienteId);

    /** Indica si el documento ya está registrado. */
    boolean existsByDocumento(String documento);

    /** Indica si otro cliente distinto del indicado ya usa el documento. */
    boolean existsByDocumentoAndClienteIdNot(String documento, UUID clienteId);
}
