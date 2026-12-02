package com.pos.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de las reglas de una venta, sin Spring ni base de datos.
 */
class VentaTest {

    private Pago pago(String monto) {
        Pago pago = new Pago();
        pago.setMetodoPagoId(java.util.UUID.randomUUID());
        pago.setMonto(new BigDecimal(monto));
        return pago;
    }

    @Test
    @DisplayName("Los pagos deben sumar exactamente el total de la venta")
    void deberiaValidarPagosQueSumanElTotal() {
        Venta venta = new Venta();
        venta.setTotal(new BigDecimal("229.90"));
        venta.agregarPago(pago("200.00"));
        venta.agregarPago(pago("29.90"));

        assertDoesNotThrow(venta::validarPagos);
    }

    @Test
    @DisplayName("Los pagos que no coinciden con el total se rechazan")
    void deberiaRechazarPagosQueNoSumanElTotal() {
        Venta venta = new Venta();
        venta.setTotal(new BigDecimal("229.90"));
        venta.agregarPago(pago("200.00"));

        assertThrows(IllegalArgumentException.class, venta::validarPagos);
    }

    @Test
    @DisplayName("Una venta sin pagos se rechaza")
    void deberiaRechazarVentaSinPagos() {
        Venta venta = new Venta();
        venta.setTotal(new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class, venta::validarPagos);
    }

    @Test
    @DisplayName("Agregar detalle y pago nulos no altera el agregado")
    void deberiaIgnorarDetalleYPagoNulos() {
        Venta venta = new Venta();
        venta.agregarDetalle(null);
        venta.agregarPago(null);

        assertTrue(venta.getDetalles().isEmpty());
        assertTrue(venta.getPagos().isEmpty());
    }

    @Test
    @DisplayName("El estado de venta se interpreta sin distinguir mayúsculas")
    void deberiaInterpretarEstadoVenta() {
        assertEquals(EstadoVenta.COMPLETADA, EstadoVenta.from("completada"));
        assertEquals(EstadoVenta.ANULADA, EstadoVenta.from(" ANULADA "));
        assertEquals(EstadoVenta.PENDIENTE, EstadoVenta.from("Pendiente"));
        assertNull(EstadoVenta.from(" "));
        assertThrows(IllegalArgumentException.class, () -> EstadoVenta.from("cancelada"));
    }
}
