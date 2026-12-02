package com.pos.api.domain.model;

import java.util.Locale;

/**
 * Tipos de movimiento de inventario registrados en el Kardex.
 */
public enum TipoMovimientoStock {
    /** Suma unidades al stock del producto. */
    ENTRADA,
    /** Resta unidades al stock del producto. */
    SALIDA,
    /** Fija el stock del producto al valor contado. */
    AJUSTE;

    /**
     * Convierte un texto de entrada en un tipo de movimiento, sin distinguir mayúsculas.
     *
     * @param valor texto recibido por la API; puede ser {@code null} o vacío
     * @return el tipo correspondiente, o {@code null} si el texto está vacío
     * @throws IllegalArgumentException si el texto no corresponde a un tipo válido
     */
    public static TipoMovimientoStock from(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Tipo de movimiento inválido: " + valor + ". Use ENTRADA, SALIDA o AJUSTE.");
        }
    }
}
