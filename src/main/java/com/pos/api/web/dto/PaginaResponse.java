package com.pos.api.web.dto;

import java.util.List;

/**
 * Envoltura de respuesta paginada para la API.
 *
 * @param contenido      elementos de la página actual
 * @param pagina         número de página (desde 0)
 * @param tamano         cantidad de elementos por página
 * @param totalElementos total de elementos disponibles
 * @param totalPaginas   total de páginas calculadas
 */
public record PaginaResponse<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas
) {
}
