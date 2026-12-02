package com.pos.api.infrastructure.persistence.projection;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Proyección del monto y la cantidad de pagos agrupados por método.
 */
public interface ResumenVentasPorMetodoPagoProjection {

    UUID getMetodoPagoId();

    String getMetodoPago();

    Long getCantidadPagos();

    BigDecimal getTotal();
}
