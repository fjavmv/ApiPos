package com.pos.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representación de salida de un producto.
 * Incluye los ids y nombres de categoría, marca y proveedor para que el cliente
 * no tenga que resolver las relaciones con llamadas adicionales.
 */
public record ProductoResponse(
        UUID productoId,
        String sku,
        String codigoBarras,
        String nombre,
        String descripcion,
        // Relaciones como Objetos de Dominio
        UUID categoriaId,
        String categoriaNombre,
        UUID marcaId,
        String marcaNombre,
        UUID proveedorId,
        String proveedorNombre,
        String presentacion,
        BigDecimal precioCompra,
        BigDecimal precioVenta,
        BigDecimal tasaImpuesto,
        Integer stockActual,
        Integer stockMinimo,
        BigDecimal descuentoPorcentaje,
        Boolean mostrarEnPos,
        Boolean estaActivo,
        LocalDateTime fechaAlta,
        LocalDateTime ultimaActualizacion
) {
}
