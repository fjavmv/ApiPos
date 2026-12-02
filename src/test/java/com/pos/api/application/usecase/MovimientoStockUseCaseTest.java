package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ProductoNoEncontradoException;
import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del registro de movimientos de inventario.
 * Aíslan la persistencia con Mockito y verifican el efecto sobre el stock.
 */
@ExtendWith(MockitoExtension.class)
class MovimientoStockUseCaseTest {

    @Mock
    private IProductoDomainRepositoryPort productoRepository;
    @Mock
    private IMovimientoStockRepositoryPort movimientoRepository;

    private MovimientoStock movimiento(UUID productoId, TipoMovimientoStock tipo, int cantidad, String motivo) {
        MovimientoStock movimiento = new MovimientoStock();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo);
        return movimiento;
    }

    @Test
    @DisplayName("Una entrada suma unidades al stock y guarda el movimiento")
    void deberiaRegistrarEntradaYSumarStock() {
        UUID productoId = UUID.randomUUID();
        Producto producto = new Producto();
        producto.setProductoId(productoId);
        producto.setStockActual(10);
        when(productoRepository.findByProductoIdParaActualizar(productoId)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any(MovimientoStock.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);
        MovimientoStock resultado = useCase.ejecutar(
                movimiento(productoId, TipoMovimientoStock.ENTRADA, 5, "  Compra proveedor  "));

        assertEquals(15, producto.getStockActual());
        assertEquals(15, resultado.getStockActualResultante());
        assertEquals("Compra proveedor", resultado.getMotivo());
        verify(productoRepository).save(producto);
        verify(movimientoRepository).save(any(MovimientoStock.class));
    }

    @Test
    @DisplayName("Una salida resta unidades al stock y guarda el movimiento")
    void deberiaRegistrarSalidaYRestarStock() {
        UUID productoId = UUID.randomUUID();
        Producto producto = new Producto();
        producto.setProductoId(productoId);
        producto.setStockActual(10);
        when(productoRepository.findByProductoIdParaActualizar(productoId)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any(MovimientoStock.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);
        MovimientoStock resultado = useCase.ejecutar(
                movimiento(productoId, TipoMovimientoStock.SALIDA, 4, "Venta"));

        assertEquals(6, producto.getStockActual());
        assertEquals(6, resultado.getStockActualResultante());
    }

    @Test
    @DisplayName("Un ajuste fija el stock al valor indicado")
    void deberiaRegistrarAjusteYFijarStock() {
        UUID productoId = UUID.randomUUID();
        Producto producto = new Producto();
        producto.setProductoId(productoId);
        producto.setStockActual(10);
        when(productoRepository.findByProductoIdParaActualizar(productoId)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any(MovimientoStock.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);
        useCase.ejecutar(movimiento(productoId, TipoMovimientoStock.AJUSTE, 3, "Conteo físico"));

        assertEquals(3, producto.getStockActual());
    }

    @Test
    @DisplayName("Una salida mayor al stock se rechaza sin persistir cambios")
    void deberiaRechazarSalidaSinStockSuficiente() {
        UUID productoId = UUID.randomUUID();
        Producto producto = new Producto();
        producto.setProductoId(productoId);
        producto.setStockActual(5);
        when(productoRepository.findByProductoIdParaActualizar(productoId)).thenReturn(Optional.of(producto));

        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(movimiento(productoId, TipoMovimientoStock.SALIDA, 8, "Venta")));
        assertEquals(5, producto.getStockActual());
        verify(productoRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un movimiento sin producto existente lanza excepción 404")
    void deberiaRechazarMovimientoDeProductoInexistente() {
        UUID productoId = UUID.randomUUID();
        when(productoRepository.findByProductoIdParaActualizar(productoId)).thenReturn(Optional.empty());

        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);

        assertThrows(ProductoNoEncontradoException.class,
                () -> useCase.ejecutar(movimiento(productoId, TipoMovimientoStock.ENTRADA, 1, "Compra")));
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un movimiento sin motivo se rechaza antes de consultar el producto")
    void deberiaRechazarMovimientoSinMotivo() {
        UUID productoId = UUID.randomUUID();
        RegistrarMovimientoStockUseCase useCase = new RegistrarMovimientoStockUseCase(
                productoRepository, movimientoRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(movimiento(productoId, TipoMovimientoStock.ENTRADA, 1, "   ")));
        verifyNoInteractions(productoRepository, movimientoRepository);
    }

    @Test
    @DisplayName("El tipo de movimiento se interpreta sin distinguir mayúsculas")
    void deberiaInterpretarTipoSinDistinguirMayusculas() {
        assertEquals(TipoMovimientoStock.SALIDA, TipoMovimientoStock.from("salida"));
        assertEquals(TipoMovimientoStock.AJUSTE, TipoMovimientoStock.from(" Ajuste "));
        assertNull(TipoMovimientoStock.from(" "));
        assertThrows(IllegalArgumentException.class, () -> TipoMovimientoStock.from("traslado"));
    }
}
