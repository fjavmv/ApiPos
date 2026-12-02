package com.pos.api.domain.model;

import java.util.List;

/**
 * Resultado paginado independiente del framework de persistencia.
 *
 * @param contenido       elementos de la página actual
 * @param pagina          número de página (desde 0)
 * @param tamano          cantidad de elementos por página
 * @param totalElementos  total de elementos disponibles
 * @param totalPaginas    total de páginas calculadas
 */
public record Pagina<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas
) {
}
