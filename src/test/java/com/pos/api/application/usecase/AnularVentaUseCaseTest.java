package com.pos.api.application.usecase;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.VentaNoEncontradaException;
import com.pos.api.domain.model.DetalleVenta;
import com.pos.api.domain.model.EstadoVenta;
import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.model.Venta;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import com.pos.api.domain.port.IVentaRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la anulación de ventas.
 * Verifican permisos, turno abierto, reposición de stock y auditoría con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class AnularVentaUseCaseTest {

    @Mock
    private IVentaRepositoryPort ventaRepository;
    @Mock
    private ITurnoCajaRepositoryPort turnoRepository;
    @Mock
    private IUsuarioRepositoryPort usuarioRepository;
    @Mock
    private IProductoDomainRepositoryPort productoRepository;
    @Mock
    private IMovimientoStockRepositoryPort movimientoRepository;

    private AnularVentaUseCase useCase() {
        return new AnularVentaUseCase(ventaRepository, turnoRepository,
                usuarioRepository, productoRepository, movimientoRepository);
    }

    private Usuario usuario(String rol) {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(UUID.randomUUID());
        usuario.setEmail("admin@pos.local");
        usuario.setEstaActivo(true);
        Rol rolDomain = new Rol();
        rolDomain.setNombre(rol);
        rolDomain.setEstaActivo(true);
        usuario.setRol(rolDomain);
        return usuario;
    }

    private TurnoCaja turno(UUID turnoId, boolean abierto) {
        TurnoCaja turno = TurnoCaja.abrir(
                UUID.randomUUID(), LocalDateTime.now(), new BigDecimal("100.00"));
        turno.setTurnoCajaId(turnoId);
        if (!abierto) {
            turno.cerrar(new BigDecimal("100.00"), new BigDecimal("100.00"), LocalDateTime.now());
        }
        return turno;
    }

    private Venta venta(UUID ventaId, UUID turnoId, UUID productoId, int cantidad) {
        Venta venta = new Venta();
        venta.setVentaId(ventaId);
        venta.setNumeroTicket("TICK-000001");
        venta.setTurnoCajaId(turnoId);
        venta.setEstado(EstadoVenta.COMPLETADA);
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProductoId(productoId);
        detalle.setCantidad(cantidad);
        venta.agregarDetalle(detalle);
        return venta;
    }

    private Producto producto(UUID productoId, int stock) {
        Producto producto = new Producto();
        producto.setProductoId(productoId);
        producto.setNombre("Agua");
        producto.setSku("BEB-001");
        producto.setStockActual(stock);
        return producto;
    }

    @Test
    @DisplayName("Anular repone stock, registra la entrada al Kardex y audita la venta")
    void deberiaAnularVenta() {
        UUID ventaId = UUID.randomUUID();
        UUID turnoId = UUID.randomUUID();
        UUID productoId = UUID.randomUUID();
        Usuario admin = usuario("Administrador");
        TurnoCaja turno = turno(turnoId, true);
        Venta venta = venta(ventaId, turnoId, productoId, 2);
        Producto producto = producto(productoId, 8);

        when(ventaRepository.findByIdParaActualizar(ventaId)).thenReturn(Optional.of(venta));
        when(usuarioRepository.findByEmail("admin@pos.local")).thenReturn(Optional.of(admin));
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(productoRepository.findByProductoIdParaActualizar(productoId))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.registrarAnulacion(
                eq(ventaId), eq(admin.getUsuarioId()), eq("Cliente devolvió"),
                any(LocalDateTime.class)))
                .thenAnswer(inv -> venta);

        Venta resultado = useCase().anular(ventaId, " ADMIN@POS.LOCAL ", "  Cliente devolvió  ");

        assertEquals(EstadoVenta.ANULADA, resultado.getEstado());
        assertEquals(10, producto.getStockActual());
        assertNotNull(venta.getFechaAnulacion());
        assertEquals("Cliente devolvió", venta.getMotivoAnulacion());

        ArgumentCaptor<MovimientoStock> captor = ArgumentCaptor.forClass(MovimientoStock.class);
        verify(movimientoRepository).save(captor.capture());
        MovimientoStock movimiento = captor.getValue();
        assertEquals(TipoMovimientoStock.ENTRADA, movimiento.getTipo());
        assertEquals(2, movimiento.getCantidad());
        assertEquals("Anulación TICK-000001", movimiento.getMotivo());
        assertEquals(admin.getUsuarioId(), movimiento.getUsuarioId());
        assertEquals(ventaId, movimiento.getVentaId());
    }

    @Test
    @DisplayName("Una venta inexistente responde 404 sin tocar stock")
    void deberiaRechazarVentaInexistente() {
        UUID ventaId = UUID.randomUUID();
        when(ventaRepository.findByIdParaActualizar(ventaId)).thenReturn(Optional.empty());

        assertThrows(VentaNoEncontradaException.class,
                () -> useCase().anular(ventaId, "admin@pos.local", "Motivo"));
        verifyNoInteractions(turnoRepository, productoRepository, movimientoRepository);
    }

    @Test
    @DisplayName("Un cajero no puede anular ventas")
    void deberiaRechazarUsuarioNoAdministrador() {
        UUID ventaId = UUID.randomUUID();
        Venta venta = venta(ventaId, UUID.randomUUID(), UUID.randomUUID(), 1);
        Usuario cajero = usuario("Cajero");
        when(ventaRepository.findByIdParaActualizar(ventaId)).thenReturn(Optional.of(venta));
        when(usuarioRepository.findByEmail("admin@pos.local")).thenReturn(Optional.of(cajero));

        assertThrows(AccesoDenegadoException.class,
                () -> useCase().anular(ventaId, "admin@pos.local", "Motivo"));
        verifyNoInteractions(productoRepository, movimientoRepository);
        assertEquals(EstadoVenta.COMPLETADA, venta.getEstado());
    }

    @Test
    @DisplayName("No se puede anular una venta de un turno cerrado")
    void deberiaRechazarTurnoCerrado() {
        UUID ventaId = UUID.randomUUID();
        UUID turnoId = UUID.randomUUID();
        Venta venta = venta(ventaId, turnoId, UUID.randomUUID(), 1);
        Usuario admin = usuario("Administrador");
        when(ventaRepository.findByIdParaActualizar(ventaId)).thenReturn(Optional.of(venta));
        when(usuarioRepository.findByEmail("admin@pos.local")).thenReturn(Optional.of(admin));
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno(turnoId, false)));

        assertThrows(IllegalArgumentException.class,
                () -> useCase().anular(ventaId, "admin@pos.local", "Motivo"));
        verifyNoInteractions(productoRepository, movimientoRepository);
        assertEquals(EstadoVenta.COMPLETADA, venta.getEstado());
    }

    @Test
    @DisplayName("Una venta ya anulada no se puede anular de nuevo")
    void deberiaRechazarVentaYaAnulada() {
        UUID ventaId = UUID.randomUUID();
        UUID turnoId = UUID.randomUUID();
        Venta venta = venta(ventaId, turnoId, UUID.randomUUID(), 1);
        venta.setEstado(EstadoVenta.ANULADA);
        Usuario admin = usuario("Administrador");
        when(ventaRepository.findByIdParaActualizar(ventaId)).thenReturn(Optional.of(venta));
        when(usuarioRepository.findByEmail("admin@pos.local")).thenReturn(Optional.of(admin));
        when(turnoRepository.findById(turnoId))
                .thenReturn(Optional.of(turno(turnoId, true)));

        assertThrows(IllegalArgumentException.class,
                () -> useCase().anular(ventaId, "admin@pos.local", "Motivo"));
        verifyNoInteractions(productoRepository, movimientoRepository);
    }

    @Test
    @DisplayName("El motivo de anulación es obligatorio")
    void deberiaRechazarMotivoVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase().anular(UUID.randomUUID(), "admin@pos.local", "   "));
        verifyNoInteractions(ventaRepository, productoRepository, movimientoRepository);
    }
}
