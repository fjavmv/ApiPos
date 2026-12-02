package com.pos.api.infrastructure.persistence.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Proyección de la consulta nativa de ventas agrupadas por día.
 * PostgreSQL/JDBC entrega la columna {@code date} como {@link LocalDate}.
 */
public interface VentasPorDiaProjection {

    LocalDate getFecha();

    Long getCantidadVentas();

    BigDecimal getTotal();
}
