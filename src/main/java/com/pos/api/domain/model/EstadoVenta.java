package com.pos.api.domain.model;

import java.util.Arrays;

/**
 * Estado de una venta. Se persiste con el valor visible ("Completada", "Anulada", "Pendiente").
 */
public enum EstadoVenta {
    COMPLETADA("Completada"),
    ANULADA("Anulada"),
    PENDIENTE("Pendiente");

    private final String valor;

    EstadoVenta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    /** Interpreta el estado sin distinguir mayúsculas; devuelve {@code null} si el texto está vacío. */
    public static EstadoVenta from(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String buscado = valor.trim();
        return Arrays.stream(values())
                .filter(estado -> estado.valor.equalsIgnoreCase(buscado)
                        || estado.name().equalsIgnoreCase(buscado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Estado de venta inválido: " + valor));
    }
}
