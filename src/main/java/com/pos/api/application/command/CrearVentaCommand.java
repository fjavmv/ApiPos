package com.pos.api.application.command;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Comando de entrada para registrar una venta.
 * Solo lleva referencias y cantidades: los precios y totales los calcula el servidor.
 */
public record CrearVentaCommand(
        UUID clienteId,
        List<Item> items,
        List<Pago> pagos
) {
    /** Producto y cantidad solicitados. */
    public record Item(UUID productoId, int cantidad) {
    }

    /** Pago informado por el cliente del POS. */
    public record Pago(UUID metodoPagoId, BigDecimal monto, BigDecimal montoRecibido, String referencia) {
    }
}
