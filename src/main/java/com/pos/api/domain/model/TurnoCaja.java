package com.pos.api.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Modelo de dominio de un turno de caja.
 * Un turno nace abierto con un monto inicial y se cierra una sola vez con el efectivo contado.
 */
public class TurnoCaja extends BaseDomain {
    private UUID turnoCajaId;
    private UUID usuarioAperturaId;
    private String usuarioAperturaNombre;
    private LocalDateTime fechaApertura;
    private BigDecimal montoInicial;
    private LocalDateTime fechaCierre;
    private BigDecimal montoFinalSistema;
    private BigDecimal montoFinalReal;
    private BigDecimal diferencia;
    private EstadoTurnoCaja estado;

    public TurnoCaja() {}

    /** Abre un turno nuevo con el monto inicial indicado. */
    public static TurnoCaja abrir(UUID usuarioAperturaId, LocalDateTime fechaApertura, BigDecimal montoInicial) {
        if (usuarioAperturaId == null) {
            throw new IllegalArgumentException("El usuario de apertura es obligatorio.");
        }
        TurnoCaja turno = new TurnoCaja();
        turno.usuarioAperturaId = usuarioAperturaId;
        turno.fechaApertura = fechaApertura;
        turno.montoInicial = normalizarMonto(montoInicial, "El monto inicial es obligatorio.");
        turno.estado = EstadoTurnoCaja.ABIERTO;
        return turno;
    }

    /**
     * Cierra el turno calculando la diferencia como efectivo real menos efectivo del sistema.
     */
    public void cerrar(BigDecimal montoFinalSistema,
                       BigDecimal montoFinalReal,
                       LocalDateTime fechaCierre) {
        if (!estaAbierto()) {
            throw new IllegalArgumentException("El turno de caja ya está cerrado.");
        }
        BigDecimal sistema = normalizarMonto(montoFinalSistema, "El monto final del sistema es obligatorio.");
        BigDecimal real = normalizarMonto(montoFinalReal, "El monto final real es obligatorio.");
        this.montoFinalSistema = sistema;
        this.montoFinalReal = real;
        this.diferencia = real.subtract(sistema);
        this.fechaCierre = fechaCierre;
        this.estado = EstadoTurnoCaja.CERRADO;
    }

    public boolean estaAbierto() {
        return estado == EstadoTurnoCaja.ABIERTO;
    }

    private static BigDecimal normalizarMonto(BigDecimal monto, String mensajeObligatorio) {
        if (monto == null) {
            throw new IllegalArgumentException(mensajeObligatorio);
        }
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("Los montos de caja no pueden ser negativos.");
        }
        return monto.setScale(2, RoundingMode.HALF_UP);
    }

    public UUID getTurnoCajaId() {
        return turnoCajaId;
    }

    public void setTurnoCajaId(UUID turnoCajaId) {
        this.turnoCajaId = turnoCajaId;
    }

    public UUID getUsuarioAperturaId() {
        return usuarioAperturaId;
    }

    public void setUsuarioAperturaId(UUID usuarioAperturaId) {
        this.usuarioAperturaId = usuarioAperturaId;
    }

    public String getUsuarioAperturaNombre() {
        return usuarioAperturaNombre;
    }

    public void setUsuarioAperturaNombre(String usuarioAperturaNombre) {
        this.usuarioAperturaNombre = usuarioAperturaNombre;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public BigDecimal getMontoInicial() {
        return montoInicial;
    }

    public void setMontoInicial(BigDecimal montoInicial) {
        this.montoInicial = montoInicial;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public BigDecimal getMontoFinalSistema() {
        return montoFinalSistema;
    }

    public void setMontoFinalSistema(BigDecimal montoFinalSistema) {
        this.montoFinalSistema = montoFinalSistema;
    }

    public BigDecimal getMontoFinalReal() {
        return montoFinalReal;
    }

    public void setMontoFinalReal(BigDecimal montoFinalReal) {
        this.montoFinalReal = montoFinalReal;
    }

    public BigDecimal getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(BigDecimal diferencia) {
        this.diferencia = diferencia;
    }

    public EstadoTurnoCaja getEstado() {
        return estado;
    }

    public void setEstado(EstadoTurnoCaja estado) {
        this.estado = estado;
    }
}
