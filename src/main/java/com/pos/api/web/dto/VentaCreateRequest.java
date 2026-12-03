package com.pos.api.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Cuerpo de entrada para registrar una venta.
 * El servidor calcula precios, impuestos, descuentos y totales a partir del catálogo.
 */
public record VentaCreateRequest(
        UUID clienteId,
        @NotEmpty(message = "La venta debe tener al menos un producto.")
        List<@Valid ItemVentaRequest> items,
        @NotEmpty(message = "La venta debe tener al menos un pago.")
        List<@Valid PagoVentaRequest> pagos
) {
    /** Producto y cantidad solicitados. */
    public record ItemVentaRequest(
            @NotNull(message = "El producto es obligatorio.")
            UUID productoId,
            @NotNull(message = "La cantidad es obligatoria.")
            @Min(value = 1, message = "La cantidad debe ser mayor a cero.")
            Integer cantidad
    ) {
    }

    /** Pago informado por el POS. */
    public record PagoVentaRequest(
            @NotNull(message = "El método de pago es obligatorio.")
            UUID metodoPagoId,
            @NotNull(message = "El monto es obligatorio.")
            @DecimalMin(value = "0.01", message = "El monto del pago debe ser mayor a cero.")
            @Digits(integer = 8, fraction = 2, message = "El monto admite hasta 8 enteros y 2 decimales.")
            BigDecimal monto,
            @DecimalMin(value = "0.00", message = "El monto recibido no puede ser negativo.")
            @Digits(integer = 8, fraction = 2, message = "El monto recibido admite hasta 8 enteros y 2 decimales.")
            BigDecimal montoRecibido,
            @Size(max = 100, message = "La referencia admite hasta 100 caracteres.")
            String referencia
    ) {
    }
}
