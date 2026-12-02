package com.pos.api.domain.port;

import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Pagina;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de marcas.
 */
public interface IMarcaRepositoryPort {

    /** Busca marcas de forma paginada, opcionalmente incluyendo las inactivas. */
    Pagina<Marca> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda una marca nueva o actualiza una existente. */
    Marca save(Marca marca);

    /** Busca una marca por su identificador. */
    Optional<Marca> findById(UUID marcaId);

    /** Aplica borrado lógico a la marca indicada. */
    void eliminar(UUID marcaId);

    /** Indica si existe una marca con el id indicado. */
    boolean existsById(UUID marcaId);

    /** Indica si el nombre ya está registrado. */
    boolean existsByNombre(String nombre);

    /** Indica si otra marca distinta de la indicada ya usa el nombre. */
    boolean existsByNombreAndMarcaIdNot(String nombre, UUID marcaId);
}
