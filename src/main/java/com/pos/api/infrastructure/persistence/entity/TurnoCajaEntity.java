package com.pos.api.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code turnos_caja}.
 * {@code estado} se guarda como texto visible para respetar el modelo de datos.
 */
@Entity
@Table(name = "turnos_caja")
public class TurnoCajaEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID turnoCajaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_apertura_id", nullable = false)
    private UsuarioEntity usuarioApertura;

    @Column(name = "fecha_apertura", nullable = false)
    private LocalDateTime fechaApertura;

    @Column(name = "monto_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoInicial;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "monto_final_sistema", precision = 10, scale = 2)
    private BigDecimal montoFinalSistema;

    @Column(name = "monto_final_real", precision = 10, scale = 2)
    private BigDecimal montoFinalReal;

    @Column(precision = 10, scale = 2)
    private BigDecimal diferencia;

    @Column(nullable = false, length = 20)
    private String estado;

    public UUID getTurnoCajaId() {
        return turnoCajaId;
    }

    public void setTurnoCajaId(UUID turnoCajaId) {
        this.turnoCajaId = turnoCajaId;
    }

    public UsuarioEntity getUsuarioApertura() {
        return usuarioApertura;
    }

    public void setUsuarioApertura(UsuarioEntity usuarioApertura) {
        this.usuarioApertura = usuarioApertura;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
