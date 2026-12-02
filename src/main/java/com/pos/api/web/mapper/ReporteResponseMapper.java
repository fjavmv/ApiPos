package com.pos.api.web.mapper;

import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.web.dto.ProductoMasVendidoResponse;
import com.pos.api.web.dto.ProductoStockBajoResponse;
import com.pos.api.web.dto.ResumenVentasPorMetodoPagoResponse;
import com.pos.api.web.dto.ResumenVentasResponse;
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
}
