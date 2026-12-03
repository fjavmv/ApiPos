package com.pos.api.web.mapper;

import com.pos.api.domain.model.DetalleVenta;
import com.pos.api.domain.model.Pago;
import com.pos.api.domain.model.Venta;
import com.pos.api.web.dto.DetalleVentaResponse;
import com.pos.api.web.dto.PagoResponse;
import com.pos.api.web.dto.VentaResponse;
import com.pos.api.web.dto.VentaResumenResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de salida de ventas.
 */
@Component
public class VentaResponseMapper {

    public VentaResumenResponse toResumen(Venta domain) {
        if (domain == null) {
            return null;
        }
        return new VentaResumenResponse(
                domain.getVentaId(),
                domain.getNumeroTicket(),
                domain.getClienteId(),
                domain.getClienteNombre(),
                domain.getClienteDocumento(),
                domain.getUsuarioId(),
                domain.getUsuarioNombre(),
                domain.getTurnoCajaId(),
                domain.getFechaVenta(),
                domain.getSubtotal(),
                domain.getTotalImpuestos(),
                domain.getTotalDescuentos(),
                domain.getTotal(),
                domain.getEstado() == null ? null : domain.getEstado().getValor(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }

    public VentaResponse toResponse(Venta domain) {
        if (domain == null) {
            return null;
        }
        List<DetalleVentaResponse> detalles = domain.getDetalles().stream()
                .map(this::toResponse)
                .toList();
        List<PagoResponse> pagos = domain.getPagos().stream()
                .map(this::toResponse)
                .toList();
        return new VentaResponse(
                domain.getVentaId(),
                domain.getNumeroTicket(),
                domain.getClienteId(),
                domain.getClienteNombre(),
                domain.getClienteDocumento(),
                domain.getUsuarioId(),
                domain.getUsuarioNombre(),
                domain.getTurnoCajaId(),
                domain.getFechaVenta(),
                domain.getSubtotal(),
                domain.getTotalImpuestos(),
                domain.getTotalDescuentos(),
                domain.getTotal(),
                domain.getEstado() == null ? null : domain.getEstado().getValor(),
                domain.getFechaAnulacion(),
                domain.getUsuarioAnulacionId(),
                domain.getMotivoAnulacion(),
                detalles,
                pagos,
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }

    private DetalleVentaResponse toResponse(DetalleVenta domain) {
        return new DetalleVentaResponse(
                domain.getDetalleVentaId(),
                domain.getProductoId(),
                domain.getProductoNombre(),
                domain.getProductoSku(),
                domain.getCantidad(),
                domain.getPrecioUnitario(),
                domain.getDescuentoItem(),
                domain.getSubtotal()
        );
    }

    private PagoResponse toResponse(Pago domain) {
        return new PagoResponse(
                domain.getPagoId(),
                domain.getMetodoPagoId(),
                domain.getMetodoPagoNombre(),
                domain.getMonto(),
                domain.getMontoRecibido(),
                domain.getCambioEntregado(),
                domain.getReferencia()
        );
    }
}
