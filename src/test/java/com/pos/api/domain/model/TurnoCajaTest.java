package com.pos.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de las reglas del turno de caja, sin Spring ni base de datos.
 */
class TurnoCajaTest {

    @Test
    @DisplayName("Abrir un turno lo deja abierto y normaliza el monto a dos decimales")
    void deberiaAbrirTurnoNormalizandoMonto() {
        UUID usuarioId = UUID.randomUUID();
        LocalDateTime fecha = LocalDateTime.now();

        TurnoCaja turno = TurnoCaja.abrir(usuarioId, fecha, new BigDecimal("100.005"));

        assertEquals(usuarioId, turno.getUsuarioAperturaId());
        assertEquals(fecha, turno.getFechaApertura());
        assertEquals(new BigDecimal("100.01"), turno.getMontoInicial());
        assertEquals(EstadoTurnoCaja.ABIERTO, turno.getEstado());
        assertTrue(turno.estaAbierto());
    }

    @Test
    @DisplayName("Abrir con monto nulo o negativo se rechaza")
    void deberiaRechazarMontoInicialInvalido() {
        UUID usuarioId = UUID.randomUUID();
        LocalDateTime fecha = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class,
                () -> TurnoCaja.abrir(usuarioId, fecha, null));
        assertThrows(IllegalArgumentException.class,
                () -> TurnoCaja.abrir(usuarioId, fecha, new BigDecimal("-1")));
    }

    @Test
    @DisplayName("Cerrar un turno calcula la diferencia como real menos sistema")
    void deberiaCerrarYCalcularDiferencia() {
        TurnoCaja turno = TurnoCaja.abrir(UUID.randomUUID(), LocalDateTime.now(), new BigDecimal("100.00"));
        LocalDateTime cierre = LocalDateTime.now();

        turno.cerrar(new BigDecimal("100.00"), new BigDecimal("90.50"), cierre);

        assertEquals(EstadoTurnoCaja.CERRADO, turno.getEstado());
        assertEquals(cierre, turno.getFechaCierre());
        assertEquals(new BigDecimal("100.00"), turno.getMontoFinalSistema());
        assertEquals(new BigDecimal("90.50"), turno.getMontoFinalReal());
        assertEquals(new BigDecimal("-9.50"), turno.getDiferencia());
        assertFalse(turno.estaAbierto());
    }

    @Test
    @DisplayName("Un turno no se puede cerrar dos veces")
    void deberiaRechazarCierreDuplicado() {
        TurnoCaja turno = TurnoCaja.abrir(UUID.randomUUID(), LocalDateTime.now(), new BigDecimal("100.00"));
        turno.cerrar(new BigDecimal("100.00"), new BigDecimal("100.00"), LocalDateTime.now());

        assertThrows(IllegalArgumentException.class,
                () -> turno.cerrar(new BigDecimal("100.00"), new BigDecimal("80.00"), LocalDateTime.now()));
        assertEquals(new BigDecimal("100.00"), turno.getMontoFinalReal());
    }

    @Test
    @DisplayName("Cerrar con montos nulos o negativos se rechaza y mantiene el turno abierto")
    void deberiaRechazarMontosFinalesInvalidos() {
        TurnoCaja turno = TurnoCaja.abrir(UUID.randomUUID(), LocalDateTime.now(), new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class,
                () -> turno.cerrar(new BigDecimal("100.00"), null, LocalDateTime.now()));
        assertThrows(IllegalArgumentException.class,
                () -> turno.cerrar(null, new BigDecimal("100.00"), LocalDateTime.now()));
        assertThrows(IllegalArgumentException.class,
                () -> turno.cerrar(new BigDecimal("100.00"), new BigDecimal("-1"), LocalDateTime.now()));
        assertTrue(turno.estaAbierto());
        assertNull(turno.getFechaCierre());
    }

    @Test
    @DisplayName("El estado se interpreta sin distinguir mayúsculas")
    void deberiaInterpretarEstado() {
        assertEquals(EstadoTurnoCaja.ABIERTO, EstadoTurnoCaja.from("abierto"));
        assertEquals(EstadoTurnoCaja.CERRADO, EstadoTurnoCaja.from(" CERRADO "));
        assertNull(EstadoTurnoCaja.from(" "));
        assertThrows(IllegalArgumentException.class, () -> EstadoTurnoCaja.from("pausado"));
    }
}
