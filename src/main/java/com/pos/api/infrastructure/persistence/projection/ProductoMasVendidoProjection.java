package com.pos.api.infrastructure.persistence.projection;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Proyección de unidades e importe vendidos por producto.
 */
public interface ProductoMasVendidoProjection {

    UUID getProductoId();

    String getSku();

    String getNombre();

    Long getCantidadVendida();

    BigDecimal getTotalVendido();
}
