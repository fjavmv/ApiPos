package com.pos.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del cálculo de cambio en pagos.
 */
class PagoTest {

    private Pago pago(String monto) {
        Pago pago = new Pago();
        pago.setMonto(new BigDecimal(monto));
        return pago;
    }

    @Test
    @DisplayName("En efectivo, el cambio es lo recibido menos el monto del pago")
    void deberiaCalcularCambioEnEfectivo() {
        Pago pago = pago("300.00");

        pago.registrarPagoEfectivo(new BigDecimal("500.00"));

        assertEquals(new BigDecimal("500.00"), pago.getMontoRecibido());
        assertEquals(new BigDecimal("200.00"), pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Si el cliente paga el monto exacto, el cambio es cero")
    void deberiaCalcularCambioCeroConPagoExacto() {
        Pago pago = pago("300.00");

        pago.registrarPagoEfectivo(new BigDecimal("300.00"));

        assertEquals(new BigDecimal("300.00"), pago.getMontoRecibido());
        assertEquals(new BigDecimal("0.00"), pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Si no se envía monto recibido en efectivo, se asume pago exacto")
    void deberiaAsumirPagoExactoCuandoNoSeEnviaRecibido() {
        Pago pago = pago("300.00");

        pago.registrarPagoEfectivo(null);

        assertEquals(new BigDecimal("300.00"), pago.getMontoRecibido());
        assertEquals(new BigDecimal("0.00"), pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Un pago en efectivo con monto insuficiente se rechaza")
    void deberiaRechazarEfectivoInsuficiente() {
        Pago pago = pago("300.00");

        assertThrows(IllegalArgumentException.class,
                () -> pago.registrarPagoEfectivo(new BigDecimal("200.00")));
        assertNull(pago.getMontoRecibido());
        assertNull(pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Un pago no efectivo no genera cambio")
    void deberiaRegistrarPagoSinCambio() {
        Pago pago = pago("300.00");

        pago.registrarPagoSinCambio("  REF-1  ");

        assertNull(pago.getMontoRecibido());
        assertEquals(new BigDecimal("0.00"), pago.getCambioEntregado());
        assertEquals("REF-1", pago.getReferencia());
    }

    @Test
    @DisplayName("Un pago sin monto se rechaza")
    void deberiaRechazarPagoSinMonto() {
        Pago pago = new Pago();

        assertThrows(IllegalArgumentException.class,
                () -> pago.registrarPagoEfectivo(new BigDecimal("500.00")));
        assertThrows(IllegalArgumentException.class,
                () -> pago.registrarPagoSinCambio("REF-1"));
    }
}
