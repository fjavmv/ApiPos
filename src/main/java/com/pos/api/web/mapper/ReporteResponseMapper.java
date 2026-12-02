package com.pos.api.web.mapper;

import com.pos.api.domain.model.CierreTurno;
import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.domain.model.VentaPorDia;
import com.pos.api.web.dto.CierreTurnoResponse;
import com.pos.api.web.dto.ProductoMasVendidoResponse;
import com.pos.api.web.dto.ProductoStockBajoResponse;
import com.pos.api.web.dto.ResumenVentasPorMetodoPagoResponse;
import com.pos.api.web.dto.ResumenVentasResponse;
import com.pos.api.web.dto.VentaPorDiaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de los reportes.
 */
@Component
public class ReporteResponseMapper {

    public ResumenVentasResponse toResponse(ResumenVentas resumen) {
        return new ResumenVentasResponse(
                resumen.cantidadVentas(),
                resumen.subtotal(),
                resumen.totalDescuentos(),
                resumen.totalImpuestos(),
                resumen.total(),
                resumen.ticketPromedio()
        );
    }

    public ResumenVentasPorMetodoPagoResponse toResponse(ResumenVentasPorMetodoPago resumen) {
        return new ResumenVentasPorMetodoPagoResponse(
                resumen.metodoPagoId(),
                resumen.metodoPago(),
                resumen.cantidadPagos(),
                resumen.total()
        );
    }

    public ProductoMasVendidoResponse toResponse(ProductoMasVendido producto) {
        return new ProductoMasVendidoResponse(
                producto.productoId(),
                producto.sku(),
                producto.nombre(),
                producto.cantidadVendida(),
                producto.totalVendido()
        );
    }

    public ProductoStockBajoResponse toResponse(ProductoStockBajo producto) {
        return new ProductoStockBajoResponse(
                producto.productoId(),
                producto.sku(),
                producto.nombre(),
                producto.stockActual(),
                producto.stockMinimo(),
                producto.faltante()
        );
    }

    public CierreTurnoResponse toResponse(CierreTurno cierre) {
        return new CierreTurnoResponse(
                cierre.turnoCajaId(),
                cierre.usuarioAperturaId(),
                cierre.usuarioAperturaNombre(),
                cierre.fechaApertura(),
                cierre.fechaCierre(),
                cierre.estado(),
                cierre.montoInicial(),
                cierre.cantidadVentas(),
                cierre.totalVentas(),
                cierre.totalEfectivo(),
                cierre.efectivoEsperado(),
                cierre.montoFinalSistema(),
                cierre.montoFinalReal(),
                cierre.diferencia(),
                cierre.pagosPorMetodo().stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    public VentaPorDiaResponse toResponse(VentaPorDia venta) {
        return new VentaPorDiaResponse(
                venta.fecha(),
                venta.cantidadVentas(),
                venta.total()
        );
    }
}
