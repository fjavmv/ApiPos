package com.pos.api.web.mapper;

import com.pos.api.application.command.CrearVentaCommand;
import com.pos.api.web.dto.VentaCreateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada de ventas: convierte el DTO web en el comando de aplicación.
 */
@Component
public class VentaRequestMapper {

    public CrearVentaCommand toCommand(VentaCreateRequest request) {
        if (request == null) {
            return null;
        }
        return new CrearVentaCommand(
                request.clienteId(),
                request.items().stream()
                        .map(item -> new CrearVentaCommand.Item(item.productoId(), item.cantidad()))
                        .toList(),
                request.pagos().stream()
                        .map(pago -> new CrearVentaCommand.Pago(
                                pago.metodoPagoId(),
                                pago.monto(),
                                pago.montoRecibido(),
                                pago.referencia()))
                        .toList()
        );
    }
}
