package com.pos.api.domain.port;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Producto;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para la persistencia de productos.
 * Los casos de uso dependen de esta abstracción; la implementación JPA vive en
 * {@code infrastructure.persistence.adapters}.
 */
public interface IProductoDomainRepositoryPort {

    /**
     * Busca productos de forma paginada.
     *
     * @param filtro           texto libre para nombre, SKU o código de barras; {@code null} o vacío lista todo
     * @param incluirInactivos {@code true} para incluir productos con {@code estaActivo=false}
     * @param pagina           número de página (desde 0)
     * @param tamano           cantidad de elementos por página
     */
    Pagina<Producto> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano);

    /** Guarda un producto nuevo o actualiza uno existente. */
    Producto save(Producto producto);

    /** Busca un producto por su identificador. */
    Optional<Producto> findByProductoId(UUID productoId);

    /**
     * Busca un producto por su identificador y bloquea la fila hasta el fin de la transacción.
     * Se usa para actualizar el stock sin condiciones de carrera.
     */
    Optional<Producto> findByProductoIdParaActualizar(UUID productoId);

    /** Busca un producto por su SKU. */
    Optional<Producto> findBySku(String sku);

    /** Busca un producto por su código de barras. */
    Optional<Producto> findByCodigoBarras(String codigoBarras);

    /** Busca un producto por su nombre. */
    Optional<Producto> findByNombre(String nombre);

    /** Aplica borrado lógico al producto indicado. */
    void eliminarProducto(UUID productoId);

    /** Indica si el SKU ya está registrado. */
    boolean existsBySku(String sku);

    /** Indica si el código de barras ya está registrado. */
    boolean existsByCodigoBarras(String codigoBarras);

    /** Indica si otro producto distinto del indicado ya usa el SKU. */
    boolean existsBySkuAndProductoIdNot(String  sku, UUID productoId);

    /** Indica si otro producto distinto del indicado ya usa el código de barras. */
    boolean existsByCodigoBarrasAndProductoIdNot(String codigoBarras, UUID productoId);

}
