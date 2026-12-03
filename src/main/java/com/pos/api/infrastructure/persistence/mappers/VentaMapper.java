package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.DetalleVenta;
import com.pos.api.domain.model.EstadoVenta;
import com.pos.api.domain.model.Pago;
import com.pos.api.domain.model.Venta;
import com.pos.api.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mapper de persistencia de ventas entre el agregado {@link Venta} y sus entidades JPA.
 */
@Component
public class VentaMapper {

    /** Convierte la cabecera de la venta; no carga detalle ni pagos. */
    public Venta toDomain(VentaEntity entity) {
        if (entity == null) {
            return null;
        }
        Venta domain = new Venta();
        domain.setVentaId(entity.getVentaId());
        domain.setNumeroTicket(entity.getNumeroTicket());
        if (entity.getCliente() != null) {
            domain.setClienteId(entity.getCliente().getClienteId());
            domain.setClienteNombre(entity.getCliente().getNombre());
            domain.setClienteDocumento(entity.getCliente().getDocumento());
        }
        if (entity.getUsuario() != null) {
            domain.setUsuarioId(entity.getUsuario().getUsuarioId());
            domain.setUsuarioNombre(entity.getUsuario().getNombre());
        }
        domain.setTurnoCajaId(entity.getTurnoCaja() == null ? null : entity.getTurnoCaja().getTurnoCajaId());
        domain.setFechaVenta(entity.getFechaVenta());
        domain.setSubtotal(entity.getSubtotal());
        domain.setTotalImpuestos(entity.getTotalImpuestos());
        domain.setTotalDescuentos(entity.getTotalDescuentos());
        domain.setTotal(entity.getTotal());
        domain.setEstado(EstadoVenta.from(entity.getEstado()));
        domain.setFechaAnulacion(entity.getFechaAnulacion());
        domain.setUsuarioAnulacionId(entity.getUsuarioAnulacion() == null
                ? null
                : entity.getUsuarioAnulacion().getUsuarioId());
        domain.setMotivoAnulacion(entity.getMotivoAnulacion());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte la venta completa, incluyendo detalle y pagos. */
    public Venta toDomainConDetalle(VentaEntity entity) {
        Venta domain = toDomain(entity);
        if (domain == null) {
            return null;
        }
        entity.getDetalles().forEach(detalle -> domain.agregarDetalle(toDomain(detalle, entity.getVentaId())));
        entity.getPagos().forEach(pago -> domain.agregarPago(toDomain(pago, entity.getVentaId())));
        return domain;
    }

    /** Aplica los datos de auditoría de la anulación sobre una entidad gestionada. */
    public void aplicarAnulacion(VentaEntity entity,
                                 UUID usuarioAnulacionId,
                                 String motivo,
                                 LocalDateTime fechaAnulacion) {
        entity.setEstado(EstadoVenta.ANULADA.getValor());
        entity.setUsuarioAnulacion(referenciaUsuario(usuarioAnulacionId));
        entity.setMotivoAnulacion(motivo);
        entity.setFechaAnulacion(fechaAnulacion);
    }

    /** Convierte el agregado completo en entidad, enlazando el detalle y los pagos. */
    public VentaEntity toEntity(Venta domain) {
        if (domain == null) {
            return null;
        }
        VentaEntity entity = new VentaEntity();
        entity.setVentaId(domain.getVentaId());
        entity.setNumeroTicket(domain.getNumeroTicket());
        entity.setCliente(referenciaCliente(domain.getClienteId()));
        entity.setUsuario(referenciaUsuario(domain.getUsuarioId()));
        entity.setTurnoCaja(referenciaTurno(domain.getTurnoCajaId()));
        entity.setFechaVenta(domain.getFechaVenta());
        entity.setSubtotal(domain.getSubtotal());
        entity.setTotalImpuestos(domain.getTotalImpuestos());
        entity.setTotalDescuentos(domain.getTotalDescuentos());
        entity.setTotal(domain.getTotal());
        entity.setEstado(domain.getEstado() == null ? null : domain.getEstado().getValor());
        entity.setFechaAnulacion(domain.getFechaAnulacion());
        entity.setUsuarioAnulacion(referenciaUsuario(domain.getUsuarioAnulacionId()));
        entity.setMotivoAnulacion(domain.getMotivoAnulacion());
        domain.getDetalles().forEach(detalle -> {
            DetalleVentaEntity detalleEntity = toEntity(detalle);
            detalleEntity.setVenta(entity);
            entity.getDetalles().add(detalleEntity);
        });
        domain.getPagos().forEach(pago -> {
            PagoEntity pagoEntity = toEntity(pago);
            pagoEntity.setVenta(entity);
            entity.getPagos().add(pagoEntity);
        });
        return entity;
    }

    private DetalleVenta toDomain(DetalleVentaEntity entity, UUID ventaId) {
        if (entity == null) {
            return null;
        }
        DetalleVenta domain = new DetalleVenta();
        domain.setDetalleVentaId(entity.getDetalleVentaId());
        domain.setVentaId(ventaId);
        if (entity.getProducto() != null) {
            domain.setProductoId(entity.getProducto().getProductoId());
            domain.setProductoNombre(entity.getProducto().getNombre());
            domain.setProductoSku(entity.getProducto().getSku());
        }
        domain.setCantidad(entity.getCantidad());
        domain.setPrecioUnitario(entity.getPrecioUnitario());
        domain.setDescuentoItem(entity.getDescuentoItem());
        domain.setSubtotal(entity.getSubtotal());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    private Pago toDomain(PagoEntity entity, UUID ventaId) {
        if (entity == null) {
            return null;
        }
        Pago domain = new Pago();
        domain.setPagoId(entity.getPagoId());
        domain.setVentaId(ventaId);
        if (entity.getMetodoPago() != null) {
            domain.setMetodoPagoId(entity.getMetodoPago().getMetodoPagoId());
            domain.setMetodoPagoNombre(entity.getMetodoPago().getNombre());
        }
        domain.setMonto(entity.getMonto());
        domain.setMontoRecibido(entity.getMontoRecibido());
        domain.setCambioEntregado(entity.getCambioEntregado());
        domain.setReferencia(entity.getReferencia());
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    private DetalleVentaEntity toEntity(DetalleVenta domain) {
        DetalleVentaEntity entity = new DetalleVentaEntity();
        entity.setDetalleVentaId(domain.getDetalleVentaId());
        entity.setProducto(referenciaProducto(domain.getProductoId()));
        entity.setCantidad(domain.getCantidad());
        entity.setPrecioUnitario(domain.getPrecioUnitario());
        entity.setDescuentoItem(domain.getDescuentoItem());
        entity.setSubtotal(domain.getSubtotal());
        return entity;
    }

    private PagoEntity toEntity(Pago domain) {
        PagoEntity entity = new PagoEntity();
        entity.setPagoId(domain.getPagoId());
        entity.setMetodoPago(referenciaMetodoPago(domain.getMetodoPagoId()));
        entity.setMonto(domain.getMonto());
        entity.setMontoRecibido(domain.getMontoRecibido());
        entity.setCambioEntregado(domain.getCambioEntregado() == null
                ? BigDecimal.ZERO
                : domain.getCambioEntregado());
        entity.setReferencia(domain.getReferencia());
        return entity;
    }

    private ClienteEntity referenciaCliente(UUID clienteId) {
        if (clienteId == null) {
            return null;
        }
        ClienteEntity entity = new ClienteEntity();
        entity.setClienteId(clienteId);
        return entity;
    }

    private UsuarioEntity referenciaUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioEntity entity = new UsuarioEntity();
        entity.setUsuarioId(usuarioId);
        return entity;
    }

    private TurnoCajaEntity referenciaTurno(UUID turnoCajaId) {
        if (turnoCajaId == null) {
            return null;
        }
        TurnoCajaEntity entity = new TurnoCajaEntity();
        entity.setTurnoCajaId(turnoCajaId);
        return entity;
    }

    private ProductoEntity referenciaProducto(UUID productoId) {
        if (productoId == null) {
            return null;
        }
        ProductoEntity entity = new ProductoEntity();
        entity.setProductoId(productoId);
        return entity;
    }

    private MetodoPagoEntity referenciaMetodoPago(UUID metodoPagoId) {
        if (metodoPagoId == null) {
            return null;
        }
        MetodoPagoEntity entity = new MetodoPagoEntity();
        entity.setMetodoPagoId(metodoPagoId);
        return entity;
    }
}
