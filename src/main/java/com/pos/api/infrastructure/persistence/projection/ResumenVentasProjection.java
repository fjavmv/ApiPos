package com.pos.api.infrastructure.persistence.projection;

import java.math.BigDecimal;

/**
 * Proyección de los totales agregados de ventas.
 */
public interface ResumenVentasProjection {

    Long getCantidadVentas();

    BigDecimal getSubtotal();

    BigDecimal getTotalDescuentos();

    BigDecimal getTotalImpuestos();

    BigDecimal getTotal();
}
