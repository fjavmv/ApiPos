package com.pos.api.application.usecase;

import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.domain.port.IReporteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de los reportes.
 * Verifican el rango de fechas, los límites y la delegación a la persistencia.
 */
@ExtendWith(MockitoExtension.class)
class ReporteUseCaseTest {

    @Mock
    private IReporteRepositoryPort repository;

    private ConsultarReportesUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ConsultarReportesUseCase(repository);
    }

    @Test
    @DisplayName("El resumen consulta el rango de fechas inclusivo como ventana semiabierta")
    void deberiaConsultarResumenConRangoInclusivo() {
        ResumenVentas esperado = new ResumenVentas(2, new BigDecimal("200.00"),
                new BigDecimal("10.00"), new BigDecimal("39.90"), new BigDecimal("229.90"));
        when(repository.resumenVentas(any(), any())).thenReturn(esperado);

        ResumenVentas resultado = useCase.resumenVentas(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(esperado, resultado);
        verify(repository).resumenVentas(
                LocalDateTime.of(2026, 11, 1, 0, 0),
                LocalDateTime.of(2026, 12, 1, 0, 0));
    }

    @Test
    @DisplayName("Un rango con 'desde' posterior a 'hasta' se rechaza sin consultar")
    void deberiaRechazarRangoInvertido() {
        assertThrows(IllegalArgumentException.class, () -> useCase.resumenVentas(
                LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1)));

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Sin fechas se consulta el día actual")
    void deberiaUsarElDiaActualSiNoSeEnviaRango() {
        useCase.ventasPorMetodoPago(null, null);

        ArgumentCaptor<LocalDateTime> desde = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> hasta = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(repository).ventasPorMetodoPago(desde.capture(), hasta.capture());

        assertEquals(LocalDate.now().atStartOfDay(), desde.getValue());
        assertEquals(LocalDate.now().plusDays(1).atStartOfDay(), hasta.getValue());
    }

    @Test
    @DisplayName("Ventas por método de pago devuelve lo que entrega la persistencia")
    void deberiaConsultarVentasPorMetodoPago() {
        List<ResumenVentasPorMetodoPago> esperado = List.of(
                new ResumenVentasPorMetodoPago(UUID.randomUUID(), "Efectivo", 2,
                        new BigDecimal("1500.00")));
        when(repository.ventasPorMetodoPago(any(), any())).thenReturn(esperado);

        List<ResumenVentasPorMetodoPago> resultado = useCase.ventasPorMetodoPago(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1));

        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Productos más vendidos usa 10 como límite por defecto")
    void deberiaUsarLimitePorDefecto() {
        useCase.productosMasVendidos(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1), null);

        verify(repository).productosMasVendidos(any(), any(), eq(10));
    }

    @Test
    @DisplayName("El límite de productos se ajusta entre 1 y 50")
    void deberiaAjustarLimiteDeProductos() {
        LocalDate fecha = LocalDate.of(2026, 12, 1);

        useCase.productosMasVendidos(fecha, fecha, 500);
        useCase.productosMasVendidos(fecha, fecha, -3);

        verify(repository).productosMasVendidos(any(), any(), eq(50));
        verify(repository).productosMasVendidos(any(), any(), eq(1));
    }

    @Test
    @DisplayName("Stock bajo delega la consulta sin filtros de fecha")
    void deberiaConsultarStockBajo() {
        List<ProductoStockBajo> esperado = List.of(new ProductoStockBajo(
                UUID.randomUUID(), "BEB-001", "Agua", 2, 5, 3));
        when(repository.stockBajo()).thenReturn(esperado);

        List<ProductoStockBajo> resultado = useCase.stockBajo();

        assertEquals(esperado, resultado);
        verify(repository).stockBajo();
    }

    @Test
    @DisplayName("Productos más vendidos devuelve lo que entrega la persistencia")
    void deberiaConsultarProductosMasVendidos() {
        List<ProductoMasVendido> esperado = List.of(new ProductoMasVendido(
                UUID.randomUUID(), "BEB-001", "Agua", 4, new BigDecimal("8000.00")));
        when(repository.productosMasVendidos(any(), any(), eq(10))).thenReturn(esperado);

        List<ProductoMasVendido> resultado = useCase.productosMasVendidos(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1), null);

        assertEquals(esperado, resultado);
    }
}
