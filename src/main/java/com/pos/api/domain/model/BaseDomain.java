package com.pos.api.domain.model;

import java.time.LocalDateTime;

/**
 * Campos de auditoría comunes a los modelos de dominio.
 * No gestiona persistencia: las fechas las asignan las entidades JPA al guardar.
 */
public abstract class BaseDomain {
    protected LocalDateTime fechaAlta;
    protected LocalDateTime ultimaActualizacion;

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public LocalDateTime getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }
}


