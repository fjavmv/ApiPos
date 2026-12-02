package com.pos.api.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Cuerpo de entrada para actualizar un producto.
 * Incluye los flags de estado porque una actualización sí puede activar,
 * desactivar u ocultar el producto del POS.
 */
public record ProductoUpdateRequest(
        @NotBlank(message = "SKU es obligatorio.")
        @Size(max = 50)
        String sku,
        @Size(max = 50)
        String codigoBarras,
        @NotBlank(message = "Nombre obligatorio.")
        @Size(min = 3, max = 150)
        String nombre,
        @Size(max = 500)
        String descripcion,
        @NotNull(message = "La categoría es obligatoria.")
        UUID categoriaId,
        UUID marcaId,
        UUID proveedorId,
        @Size(max = 250)
        String presentacion,
        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 8, fraction = 2)
        BigDecimal precioCompra,
        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 8, fraction = 2)
        BigDecimal precioVenta,
        @NotNull
        @DecimalMin(value = "0.00")
        @DecimalMax("100.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal tasaImpuesto,
        @NotNull
        @Min(value = 0)
        Integer stockActual,
        @NotNull
        @Min(value = 0)
        Integer stockMinimo,
        @DecimalMin(value = "0.00")
        @DecimalMax(value = "100.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal descuentoPorcentaje,
        @NotNull
        Boolean mostrarEnPos,
        @NotNull
        Boolean estaActivo
) {
}
