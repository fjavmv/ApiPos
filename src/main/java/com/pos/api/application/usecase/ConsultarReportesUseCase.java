package com.pos.api.application.usecase;

import com.pos.api.domain.exception.TurnoCajaNoEncontradoException;
import com.pos.api.domain.model.CierreTurno;
import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.domain.model.VentaPorDia;
import com.pos.api.domain.port.IReporteRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso: consultar los reportes mínimos de ventas e inventario.
 * Las fechas son inclusivas para el cliente; internamente se consulta el rango
 * semiabierto {@code desde 00:00 <= fecha < (hasta + 1 día) 00:00}.
 */
@Service
public class ConsultarReportesUseCase {

    private static final Logger log = LoggerFactory.getLogger(ConsultarReportesUseCase.class);
    private static final int LIMITE_PRODUCTOS_DEFECTO = 10;
    private static final int LIMITE_PRODUCTOS_MAXIMO = 50;

    private final IReporteRepositoryPort repository;

    public ConsultarReportesUseCase(IReporteRepositoryPort repository) {
        this.repository = repository;
    }

    /** Totales de ventas completadas; si se omiten las fechas se usa el día actual. */
    public ResumenVentas resumenVentas(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = rango(desde, hasta);
        log.info("Reporte resumen de ventas desde={} hasta={}",
                rango.desde().toLocalDate(), rango.hasta().toLocalDate().minusDays(1));
        return repository.resumenVentas(rango.desde(), rango.hasta());
    }

    /** Monto y cantidad de pagos por método; si se omiten las fechas se usa el día actual. */
    public List<ResumenVentasPorMetodoPago> ventasPorMetodoPago(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = rango(desde, hasta);
        log.info("Reporte de ventas por método de pago desde={} hasta={}",
                rango.desde().toLocalDate(), rango.hasta().toLocalDate().minusDays(1));
        return repository.ventasPorMetodoPago(rango.desde(), rango.hasta());
    }

    /** Productos más vendidos; el límite se ajusta entre 1 y 50 y por defecto es 10. */
    public List<ProductoMasVendido> productosMasVendidos(LocalDate desde, LocalDate hasta,
                                                         Integer limite) {
        RangoFechas rango = rango(desde, hasta);
        int limiteSeguro = limite == null
                ? LIMITE_PRODUCTOS_DEFECTO
                : Math.min(LIMITE_PRODUCTOS_MAXIMO, Math.max(1, limite));
        log.info("Reporte de productos más vendidos desde={} hasta={} limite={}",
                rango.desde().toLocalDate(), rango.hasta().toLocalDate().minusDays(1),
                limiteSeguro);
        return repository.productosMasVendidos(rango.desde(), rango.hasta(), limiteSeguro);
    }

    /** Productos activos con stock actual en o por debajo del mínimo. */
    public List<ProductoStockBajo> stockBajo() {
        log.info("Reporte de stock bajo");
        return repository.stockBajo();
    }

    /** Resumen completo de un turno; lanza 404 si el turno no existe. */
    public CierreTurno cierreTurno(UUID turnoCajaId) {
        if (turnoCajaId == null) {
            throw new IllegalArgumentException("El turno de caja es obligatorio.");
        }
        log.info("Reporte de cierre del turno id='{}'", turnoCajaId);
        return repository.cierreTurno(turnoCajaId)
                .orElseThrow(() -> new TurnoCajaNoEncontradoException(turnoCajaId));
    }

    /** Totales de ventas completadas por día; si se omiten las fechas se usa el día actual. */
    public List<VentaPorDia> ventasPorDia(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = rango(desde, hasta);
        log.info("Reporte de ventas por día desde={} hasta={}",
                rango.desde().toLocalDate(), rango.hasta().toLocalDate().minusDays(1));
        return repository.ventasPorDia(rango.desde(), rango.hasta());
    }

    private RangoFechas rango(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = desde != null ? desde : hoy;
        LocalDate fin = hasta != null ? hasta : hoy;
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }
        return new RangoFechas(inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay());
    }

    private record RangoFechas(LocalDateTime desde, LocalDateTime hasta) {
    }
}
