package com.pos.api.domain.port;

import com.pos.api.domain.model.CierreTurno;
import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.domain.model.VentaPorDia;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para las consultas agregadas de reportes.
 * El rango se recibe como una ventana semiabierta: {@code desde <= fecha < hasta}.
 */
public interface IReporteRepositoryPort {

    /** Totales de las ventas completadas dentro del rango. */
    ResumenVentas resumenVentas(LocalDateTime desde, LocalDateTime hasta);

    /** Monto y cantidad de pagos por método dentro del rango. */
    List<ResumenVentasPorMetodoPago> ventasPorMetodoPago(LocalDateTime desde, LocalDateTime hasta);

    /** Productos con más unidades vendidas dentro del rango. */
    List<ProductoMasVendido> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite);

    /** Productos activos con stock actual en o por debajo del mínimo. */
    List<ProductoStockBajo> stockBajo();

    /** Resumen de un turno con sus ventas, pagos y arqueo; vacío si el turno no existe. */
    Optional<CierreTurno> cierreTurno(UUID turnoCajaId);

    /** Totales de ventas completadas agrupados por día dentro del rango. */
    List<VentaPorDia> ventasPorDia(LocalDateTime desde, LocalDateTime hasta);
}
