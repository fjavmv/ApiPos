package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Modelo de dominio de una venta con su detalle y sus pagos.
 * El detalle y los pagos son inmutables; la venta solo puede anularse con auditoría.
 */
public class Venta extends BaseDomain {
    private UUID ventaId;
    private String numeroTicket;
    private UUID clienteId;
    private String clienteNombre;
    private String clienteDocumento;
    private UUID usuarioId;
    private String usuarioNombre;
    private UUID turnoCajaId;
    private LocalDateTime fechaVenta;
    private BigDecimal subtotal;
    private BigDecimal totalImpuestos;
    private BigDecimal totalDescuentos;
    private BigDecimal total;
    private EstadoVenta estado;
    private LocalDateTime fechaAnulacion;
    private UUID usuarioAnulacionId;
    private String motivoAnulacion;
    private List<DetalleVenta> detalles = new ArrayList<>();
    private List<Pago> pagos = new ArrayList<>();

    /** Agrega una línea al ticket. */
    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle != null) {
            detalles.add(detalle);
        }
    }

    /** Agrega un pago al ticket. */
    public void agregarPago(Pago pago) {
        if (pago != null) {
            pagos.add(pago);
        }
    }

    /**
     * Verifica que la suma de los pagos coincida exactamente con el total de la venta.
     *
     * @throws IllegalArgumentException si no hay pagos o la suma no coincide
     */
    public void validarPagos() {
        if (pagos.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un pago.");
        }
        BigDecimal suma = pagos.stream()
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total == null || suma.compareTo(total) != 0) {
            throw new IllegalArgumentException(
                    "Los pagos deben sumar exactamente el total de la venta: " + total);
        }
    }

    /**
     * Anula una venta completada y registra la auditoría.
     * Solo se permite una vez y exige motivo.
     *
     * @throws IllegalArgumentException si la venta ya está anulada, no está completada
     *                                  o falta el motivo o el usuario
     */
    public void anular(UUID usuarioAnulacionId, String motivo, LocalDateTime fechaAnulacion) {
        if (estado == EstadoVenta.ANULADA) {
            throw new IllegalArgumentException("La venta ya está anulada.");
        }
        if (estado != EstadoVenta.COMPLETADA) {
            throw new IllegalArgumentException("Solo se pueden anular ventas completadas.");
        }
        if (usuarioAnulacionId == null) {
            throw new IllegalArgumentException("El usuario de anulación es obligatorio.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de anulación es obligatorio.");
        }
        if (fechaAnulacion == null) {
            throw new IllegalArgumentException("La fecha de anulación es obligatoria.");
        }
        this.estado = EstadoVenta.ANULADA;
        this.usuarioAnulacionId = usuarioAnulacionId;
        this.motivoAnulacion = motivo.trim();
        this.fechaAnulacion = fechaAnulacion;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }

    public String getNumeroTicket() {
        return numeroTicket;
    }

    public void setNumeroTicket(String numeroTicket) {
        this.numeroTicket = numeroTicket;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public void setUsuarioNombre(String usuarioNombre) {
        this.usuarioNombre = usuarioNombre;
    }

    public UUID getTurnoCajaId() {
        return turnoCajaId;
    }

    public void setTurnoCajaId(UUID turnoCajaId) {
        this.turnoCajaId = turnoCajaId;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(LocalDateTime fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotalImpuestos() {
        return totalImpuestos;
    }

    public void setTotalImpuestos(BigDecimal totalImpuestos) {
        this.totalImpuestos = totalImpuestos;
    }

    public BigDecimal getTotalDescuentos() {
        return totalDescuentos;
    }

    public void setTotalDescuentos(BigDecimal totalDescuentos) {
        this.totalDescuentos = totalDescuentos;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaAnulacion() {
        return fechaAnulacion;
    }

    public void setFechaAnulacion(LocalDateTime fechaAnulacion) {
        this.fechaAnulacion = fechaAnulacion;
    }

    public UUID getUsuarioAnulacionId() {
        return usuarioAnulacionId;
    }

    public void setUsuarioAnulacionId(UUID usuarioAnulacionId) {
        this.usuarioAnulacionId = usuarioAnulacionId;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public void setMotivoAnulacion(String motivoAnulacion) {
        this.motivoAnulacion = motivoAnulacion;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles == null ? new ArrayList<>() : detalles;
    }

    public List<Pago> getPagos() {
        return pagos;
    }

    public void setPagos(List<Pago> pagos) {
        this.pagos = pagos == null ? new ArrayList<>() : pagos;
    }
}
