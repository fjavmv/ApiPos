package com.pos.api.web.controller;

import com.pos.api.application.usecase.ConsultarReportesUseCase;
import com.pos.api.web.dto.CierreTurnoResponse;
import com.pos.api.web.dto.ProductoMasVendidoResponse;
import com.pos.api.web.dto.ProductoStockBajoResponse;
import com.pos.api.web.dto.ResumenVentasPorMetodoPagoResponse;
import com.pos.api.web.dto.ResumenVentasResponse;
import com.pos.api.web.dto.VentaPorDiaResponse;
import com.pos.api.web.mapper.ReporteResponseMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * API REST de reportes bajo {@code /api/reportes}.
 * Requiere rol {@code Administrador}; las fechas son opcionales y por defecto se usa el día actual.
 */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ConsultarReportesUseCase consultarReportesUseCase;
    private final ReporteResponseMapper responseMapper;

    public ReporteController(ConsultarReportesUseCase consultarReportesUseCase,
                             ReporteResponseMapper responseMapper) {
        this.consultarReportesUseCase = consultarReportesUseCase;
        this.responseMapper = responseMapper;
    }

    /** Totales de ventas completadas en el rango indicado. */
    @GetMapping("/resumen-ventas")
    public ResponseEntity<ResumenVentasResponse> resumenVentas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(responseMapper.toResponse(
                consultarReportesUseCase.resumenVentas(desde, hasta)));
    }

    /** Monto y cantidad de pagos por método en el rango indicado. */
    @GetMapping("/ventas-por-metodo-pago")
    public ResponseEntity<List<ResumenVentasPorMetodoPagoResponse>> ventasPorMetodoPago(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        List<ResumenVentasPorMetodoPagoResponse> respuesta = consultarReportesUseCase
                .ventasPorMetodoPago(desde, hasta).stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    /** Productos con más unidades vendidas en el rango indicado. */
    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<ProductoMasVendidoResponse>> productosMasVendidos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Integer limite) {
        List<ProductoMasVendidoResponse> respuesta = consultarReportesUseCase
                .productosMasVendidos(desde, hasta, limite).stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    /** Productos activos con stock actual en o por debajo del mínimo. */
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoStockBajoResponse>> stockBajo() {
        List<ProductoStockBajoResponse> respuesta = consultarReportesUseCase.stockBajo().stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    /** Resumen de caja y ventas de un turno; responde 200 o 404 si no existe. */
    @GetMapping("/cierre-turno/{turnoCajaId}")
    public ResponseEntity<CierreTurnoResponse> cierreTurno(@PathVariable UUID turnoCajaId) {
        return ResponseEntity.ok(responseMapper.toResponse(
                consultarReportesUseCase.cierreTurno(turnoCajaId)));
    }

    /** Ventas completadas agrupadas por día dentro del rango indicado. */
    @GetMapping("/ventas-por-dia")
    public ResponseEntity<List<VentaPorDiaResponse>> ventasPorDia(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        List<VentaPorDiaResponse> respuesta = consultarReportesUseCase.ventasPorDia(desde, hasta).stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }
}
