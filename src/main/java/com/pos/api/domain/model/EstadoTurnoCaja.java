package com.pos.api.domain.model;

import java.util.Arrays;

/**
 * Estado de un turno de caja. Se persiste con el valor visible ("Abierto"/"Cerrado").
 */
public enum EstadoTurnoCaja {
    ABIERTO("Abierto"),
    CERRADO("Cerrado");

    private final String valor;

    EstadoTurnoCaja(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    /** Interpreta el estado sin distinguir mayúsculas; devuelve {@code null} si el texto está vacío. */
    public static EstadoTurnoCaja from(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String buscado = valor.trim();
        return Arrays.stream(values())
                .filter(estado -> estado.valor.equalsIgnoreCase(buscado)
                        || estado.name().equalsIgnoreCase(buscado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Estado de turno inválido: " + valor));
    }
}
