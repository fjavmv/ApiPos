package com.pos.api.application.usecase;

import com.pos.api.application.command.CrearVentaCommand;
import com.pos.api.domain.exception.ClienteNoEncontradoException;
import com.pos.api.domain.exception.MetodoPagoNoEncontradoException;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import com.pos.api.domain.model.*;
import com.pos.api.domain.port.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del registro de ventas.
 * Aíslan la persistencia y verifican cálculo de totales, stock, pagos y turno.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VentaUseCaseTest {

    @Mock
    private IVentaRepositoryPort ventaRepository;
    @Mock
    private IProductoDomainRepositoryPort productoRepository;
    @Mock
    private IClienteRepositoryPort clienteRepository;
    @Mock
    private IUsuarioRepositoryPort usuarioRepository;
    @Mock
    private ITurnoCajaRepositoryPort turnoRepository;
    @Mock
    private IMetodoPagoRepositoryPort metodoPagoRepository;
    @Mock
    private IMovimientoStockRepositoryPort movimientoRepository;

    private CrearVentaUseCase useCase;
    private Usuario usuario;
    private TurnoCaja turno;
    private MetodoPago efectivo;

    @BeforeEach
    void setUp() {
        useCase = new CrearVentaUseCase(ventaRepository, productoRepository, clienteRepository,
                usuarioRepository, turnoRepository, metodoPagoRepository, movimientoRepository);

        usuario = new Usuario();
        usuario.setUsuarioId(UUID.randomUUID());
        usuario.setNombre("Cajero de prueba");
        usuario.setEmail("cajero@pos.local");
        usuario.setEstaActivo(true);

        turno = TurnoCaja.abrir(UUID.randomUUID(), LocalDateTime.now(), new BigDecimal("100.00"));
        turno.setTurnoCajaId(UUID.randomUUID());

        efectivo = new MetodoPago("Efectivo");
        efectivo.setMetodoPagoId(UUID.randomUUID());

        when(usuarioRepository.findByEmail("cajero@pos.local")).thenReturn(Optional.of(usuario));
        when(turnoRepository.findAbierto()).thenReturn(Optional.of(turno));
        when(metodoPagoRepository.findById(efectivo.getMetodoPagoId()))
                .thenReturn(Optional.of(efectivo));
        when(ventaRepository.siguienteNumeroTicket()).thenReturn(1L);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movimientoRepository.save(any(MovimientoStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta venta = inv.getArgument(0);
            venta.setVentaId(UUID.randomUUID());
            return venta;
        });
    }

    private Producto producto(String precio, String impuesto, String descuento, int stock) {
        Producto producto = new Producto();
        producto.setProductoId(UUID.randomUUID());
        producto.setSku("SKU-" + producto.getProductoId());
        producto.setNombre("Producto de prueba");
        producto.setPrecioVenta(new BigDecimal(precio));
        producto.setTasaImpuesto(new BigDecimal(impuesto));
        producto.setDescuentoPorcentaje(new BigDecimal(descuento));
        producto.setStockActual(stock);
        producto.setEstaActivo(true);
        return producto;
    }

    private CrearVentaCommand command(UUID productoId, int cantidad, String monto) {
        return new CrearVentaCommand(
                null,
                List.of(new CrearVentaCommand.Item(productoId, cantidad)),
                List.of(new CrearVentaCommand.Pago(efectivo.getMetodoPagoId(),
                        new BigDecimal(monto), null, null))
        );
    }

    private void productoDisponible(Producto producto) {
        when(productoRepository.findByProductoIdParaActualizar(producto.getProductoId()))
                .thenReturn(Optional.of(producto));
    }

    @Test
    @DisplayName("Registrar una venta calcula descuentos, impuestos, total y descuenta stock")
    void deberiaRegistrarVentaConTotalesYStock() {
        Producto producto = producto("100.00", "21.00", "5.00", 10);
        productoDisponible(producto);

        Venta venta = useCase.ejecutar(command(producto.getProductoId(), 2, "229.90"), " CAJERO@POS.LOCAL ");

        assertEquals("TICK-000001", venta.getNumeroTicket());
        assertEquals(new BigDecimal("200.00"), venta.getSubtotal());
        assertEquals(new BigDecimal("10.00"), venta.getTotalDescuentos());
        assertEquals(new BigDecimal("39.90"), venta.getTotalImpuestos());
        assertEquals(new BigDecimal("229.90"), venta.getTotal());
        assertEquals(EstadoVenta.COMPLETADA, venta.getEstado());
        assertEquals(usuario.getUsuarioId(), venta.getUsuarioId());
        assertEquals(turno.getTurnoCajaId(), venta.getTurnoCajaId());
        assertEquals(1, venta.getDetalles().size());
        assertEquals(1, venta.getPagos().size());
        assertEquals(8, producto.getStockActual());
        verify(productoRepository).save(producto);
        verify(ventaRepository).save(venta);
        verify(movimientoRepository).save(argThat(mov ->
                mov.getTipo() == TipoMovimientoStock.SALIDA
                        && mov.getCantidad() == 2
                        && venta.getVentaId().equals(mov.getVentaId())
                        && usuario.getUsuarioId().equals(mov.getUsuarioId())));
    }

    @Test
    @DisplayName("Una venta con pago mixto se acepta si la suma coincide con el total")
    void deberiaAceptarPagoMixto() {
        Producto producto = producto("50.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        MetodoPago tarjeta = new MetodoPago("Tarjeta");
        tarjeta.setMetodoPagoId(UUID.randomUUID());
        when(metodoPagoRepository.findById(tarjeta.getMetodoPagoId())).thenReturn(Optional.of(tarjeta));

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 2)),
                List.of(
                        new CrearVentaCommand.Pago(efectivo.getMetodoPagoId(), new BigDecimal("40.00"), null, null),
                        new CrearVentaCommand.Pago(tarjeta.getMetodoPagoId(), new BigDecimal("60.00"), null, "OP-1")
                ));

        Venta venta = useCase.ejecutar(comando, "cajero@pos.local");

        assertEquals(new BigDecimal("100.00"), venta.getTotal());
        assertEquals(2, venta.getPagos().size());
    }

    @Test
    @DisplayName("En efectivo, el pago registra el monto recibido y el cambio")
    void deberiaRegistrarCambioEnEfectivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(
                        efectivo.getMetodoPagoId(),
                        new BigDecimal("100.00"),
                        new BigDecimal("200.00"),
                        null)));

        Venta venta = useCase.ejecutar(comando, "cajero@pos.local");

        Pago pago = venta.getPagos().get(0);
        assertEquals(new BigDecimal("200.00"), pago.getMontoRecibido());
        assertEquals(new BigDecimal("100.00"), pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Un pago en efectivo con monto recibido menor al pago se rechaza")
    void deberiaRechazarEfectivoInsuficienteEnVenta() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(
                        efectivo.getMetodoPagoId(),
                        new BigDecimal("100.00"),
                        new BigDecimal("50.00"),
                        null)));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(comando, "cajero@pos.local"));

        assertEquals(10, producto.getStockActual());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un pago no efectivo no puede traer un monto recibido distinto")
    void deberiaRechazarCambioEnPagoNoEfectivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        MetodoPago tarjeta = new MetodoPago("Tarjeta");
        tarjeta.setMetodoPagoId(UUID.randomUUID());
        when(metodoPagoRepository.findById(tarjeta.getMetodoPagoId()))
                .thenReturn(Optional.of(tarjeta));

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(
                        tarjeta.getMetodoPagoId(),
                        new BigDecimal("100.00"),
                        new BigDecimal("200.00"),
                        "OP-1")));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(comando, "cajero@pos.local"));

        assertEquals(10, producto.getStockActual());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("En un pago no efectivo, un monto recibido igual al pago no genera cambio")
    void deberiaAceptarMontoRecibidoIgualEnPagoNoEfectivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        MetodoPago tarjeta = new MetodoPago("Tarjeta");
        tarjeta.setMetodoPagoId(UUID.randomUUID());
        when(metodoPagoRepository.findById(tarjeta.getMetodoPagoId()))
                .thenReturn(Optional.of(tarjeta));

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(
                        tarjeta.getMetodoPagoId(),
                        new BigDecimal("100.00"),
                        new BigDecimal("100.00"),
                        "OP-1")));

        Venta venta = useCase.ejecutar(comando, "cajero@pos.local");

        Pago pago = venta.getPagos().get(0);
        assertNull(pago.getMontoRecibido());
        assertEquals(new BigDecimal("0.00"), pago.getCambioEntregado());
    }

    @Test
    @DisplayName("Si los pagos no suman el total no se descuenta stock ni se guarda la venta")
    void deberiaRechazarPagosQueNoSumanElTotal() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(command(producto.getProductoId(), 1, "99.99"), "cajero@pos.local"));

        assertEquals(10, producto.getStockActual());
        verify(productoRepository, never()).save(any());
        verify(ventaRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sin stock suficiente se rechaza la venta sin persistir nada")
    void deberiaRechazarStockInsuficiente() {
        Producto producto = producto("100.00", "0.00", "0.00", 1);
        productoDisponible(producto);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(command(producto.getProductoId(), 2, "200.00"), "cajero@pos.local"));

        assertEquals(1, producto.getStockActual());
        verify(productoRepository, never()).save(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede vender sin un turno de caja abierto")
    void deberiaRechazarVentaSinTurnoAbierto() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        when(turnoRepository.findAbierto()).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(command(producto.getProductoId(), 1, "100.00"), "cajero@pos.local"));

        verify(productoRepository, never()).findByProductoIdParaActualizar(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede vender un producto inactivo")
    void deberiaRechazarProductoInactivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        producto.setEstaActivo(false);
        productoDisponible(producto);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(command(producto.getProductoId(), 1, "100.00"), "cajero@pos.local"));

        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede usar un método de pago inactivo")
    void deberiaRechazarMetodoPagoInactivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        efectivo.setEstaActivo(false);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(command(producto.getProductoId(), 1, "100.00"), "cajero@pos.local"));

        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un producto inexistente lanza 404")
    void deberiaRechazarProductoInexistente() {
        when(productoRepository.findByProductoIdParaActualizar(any()))
                .thenReturn(Optional.empty());

        assertThrows(ProductoNoEncontradoException.class,
                () -> useCase.ejecutar(command(UUID.randomUUID(), 1, "100.00"), "cajero@pos.local"));
    }

    @Test
    @DisplayName("Un método de pago inexistente lanza 404")
    void deberiaRechazarMetodoPagoInexistente() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        UUID metodoId = UUID.randomUUID();
        when(metodoPagoRepository.findById(metodoId)).thenReturn(Optional.empty());

        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(metodoId, new BigDecimal("100.00"), null, null)));

        assertThrows(MetodoPagoNoEncontradoException.class,
                () -> useCase.ejecutar(comando, "cajero@pos.local"));
    }

    @Test
    @DisplayName("Un cliente inexistente lanza 404")
    void deberiaRechazarClienteInexistente() {
        UUID clienteId = UUID.randomUUID();
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());
        Producto producto = producto("100.00", "0.00", "0.00", 10);

        CrearVentaCommand comando = new CrearVentaCommand(clienteId,
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(efectivo.getMetodoPagoId(), new BigDecimal("100.00"), null, null)));

        assertThrows(ClienteNoEncontradoException.class,
                () -> useCase.ejecutar(comando, "cajero@pos.local"));
    }

    @Test
    @DisplayName("El cliente activo se asocia a la venta")
    void deberiaAsociarClienteActivo() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        Cliente cliente = new Cliente("ABC123", "Cliente de prueba");
        cliente.setClienteId(UUID.randomUUID());
        cliente.setEstaActivo(true);
        when(clienteRepository.findById(cliente.getClienteId())).thenReturn(Optional.of(cliente));

        CrearVentaCommand comando = new CrearVentaCommand(cliente.getClienteId(),
                List.of(new CrearVentaCommand.Item(producto.getProductoId(), 1)),
                List.of(new CrearVentaCommand.Pago(efectivo.getMetodoPagoId(), new BigDecimal("100.00"), null, null)));

        Venta venta = useCase.ejecutar(comando, "cajero@pos.local");

        assertEquals(cliente.getClienteId(), venta.getClienteId());
        assertEquals("Cliente de prueba", venta.getClienteNombre());
    }

    @Test
    @DisplayName("Un producto repetido en el mismo ticket se rechaza")
    void deberiaRechazarProductoRepetido() {
        Producto producto = producto("100.00", "0.00", "0.00", 10);
        productoDisponible(producto);
        CrearVentaCommand comando = new CrearVentaCommand(null,
                List.of(
                        new CrearVentaCommand.Item(producto.getProductoId(), 1),
                        new CrearVentaCommand.Item(producto.getProductoId(), 1)
                ),
                List.of(new CrearVentaCommand.Pago(efectivo.getMetodoPagoId(), new BigDecimal("200.00"), null, null)));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(comando, "cajero@pos.local"));

        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Una venta sin productos o sin pagos se rechaza antes de consultar la persistencia")
    void deberiaRechazarCommandIncompleto() {
        CrearVentaCommand sinItems = new CrearVentaCommand(null, List.of(), List.of());
        CrearVentaCommand sinPagos = new CrearVentaCommand(null,
                List.of(new CrearVentaCommand.Item(UUID.randomUUID(), 1)), List.of());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(sinItems, "cajero@pos.local"));
        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar(sinPagos, "cajero@pos.local"));
        verifyNoInteractions(ventaRepository, productoRepository);
    }
}
