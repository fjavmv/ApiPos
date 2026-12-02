package com.pos.api.application.usecase;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.TurnoCajaNoEncontradoException;
import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.EstadoTurnoCaja;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPagoRepositoryPort;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de apertura, cierre y consulta de turnos de caja.
 * Aíslan la persistencia y el usuario autenticado con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class TurnoCajaUseCaseTest {

    @Mock
    private ITurnoCajaRepositoryPort turnoRepository;
    @Mock
    private IUsuarioRepositoryPort usuarioRepository;
    @Mock
    private IPagoRepositoryPort pagoRepository;

    private Usuario usuario(UUID usuarioId, String rol) {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(usuarioId);
        usuario.setEmail("usuario@pos.local");
        usuario.setEstaActivo(true);
        Rol rolDomain = new Rol();
        rolDomain.setNombre(rol);
        rolDomain.setEstaActivo(true);
        usuario.setRol(rolDomain);
        return usuario;
    }

    private TurnoCaja turnoAbierto(UUID turnoId, UUID usuarioId, String montoInicial) {
        TurnoCaja turno = TurnoCaja.abrir(usuarioId, LocalDateTime.now(), new BigDecimal(montoInicial));
        turno.setTurnoCajaId(turnoId);
        return turno;
    }

    @Test
    @DisplayName("Abrir un turno lo registra abierto para el usuario autenticado")
    void deberiaAbrirTurnoParaElUsuario() {
        UUID usuarioId = UUID.randomUUID();
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(usuarioId, "Cajero")));
        when(turnoRepository.existsAbierto()).thenReturn(false);
        when(turnoRepository.save(any(TurnoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        AbrirTurnoCajaUseCase useCase = new AbrirTurnoCajaUseCase(turnoRepository, usuarioRepository);
        TurnoCaja abierto = useCase.abrir(" USUARIO@POS.LOCAL ", new BigDecimal("150.00"));

        assertEquals(usuarioId, abierto.getUsuarioAperturaId());
        assertEquals(new BigDecimal("150.00"), abierto.getMontoInicial());
        assertEquals(EstadoTurnoCaja.ABIERTO, abierto.getEstado());
        assertNotNull(abierto.getFechaApertura());
        verify(turnoRepository).save(abierto);
    }

    @Test
    @DisplayName("No se puede abrir un turno si ya hay uno abierto")
    void deberiaRechazarSegundoTurnoAbierto() {
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(UUID.randomUUID(), "Cajero")));
        when(turnoRepository.existsAbierto()).thenReturn(true);

        AbrirTurnoCajaUseCase useCase = new AbrirTurnoCajaUseCase(turnoRepository, usuarioRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.abrir("usuario@pos.local", new BigDecimal("100.00")));
        verify(turnoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Abrir con monto negativo se rechaza antes de comprobar si hay turno abierto")
    void deberiaRechazarMontoInicialNegativo() {
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(UUID.randomUUID(), "Cajero")));

        AbrirTurnoCajaUseCase useCase = new AbrirTurnoCajaUseCase(turnoRepository, usuarioRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.abrir("usuario@pos.local", new BigDecimal("-1")));
        verify(turnoRepository, never()).existsAbierto();
        verify(turnoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Abrir con un usuario inexistente lanza 404")
    void deberiaRechazarAperturaDeUsuarioInexistente() {
        when(usuarioRepository.findByEmail("usuario@pos.local")).thenReturn(Optional.empty());

        AbrirTurnoCajaUseCase useCase = new AbrirTurnoCajaUseCase(turnoRepository, usuarioRepository);

        assertThrows(UsuarioNoEncontradoException.class,
                () -> useCase.abrir("usuario@pos.local", new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("El usuario que abrió el turno puede cerrarlo y se calcula la diferencia")
    void deberiaCerrarTurnoElMismoUsuario() {
        UUID usuarioId = UUID.randomUUID();
        UUID turnoId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, usuarioId, "100.00");
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(usuarioId, "Cajero")));
        when(turnoRepository.save(any(TurnoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);
        TurnoCaja cerrado = useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("90.50"));

        assertEquals(EstadoTurnoCaja.CERRADO, cerrado.getEstado());
        assertEquals(new BigDecimal("100.00"), cerrado.getMontoFinalSistema());
        assertEquals(new BigDecimal("90.50"), cerrado.getMontoFinalReal());
        assertEquals(new BigDecimal("-9.50"), cerrado.getDiferencia());
        assertNotNull(cerrado.getFechaCierre());
        verify(turnoRepository).save(turno);
    }

    @Test
    @DisplayName("El cierre suma los pagos en efectivo de las ventas del turno")
    void deberiaSumarEfectivoDeVentasAlMontoDelSistema() {
        UUID usuarioId = UUID.randomUUID();
        UUID turnoId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, usuarioId, "100.00");
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(usuarioId, "Cajero")));
        when(pagoRepository.sumarEfectivoPorTurno(turnoId)).thenReturn(new BigDecimal("50.00"));
        when(turnoRepository.save(any(TurnoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);
        TurnoCaja cerrado = useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("140.00"));

        assertEquals(new BigDecimal("150.00"), cerrado.getMontoFinalSistema());
        assertEquals(new BigDecimal("140.00"), cerrado.getMontoFinalReal());
        assertEquals(new BigDecimal("-10.00"), cerrado.getDiferencia());
    }

    @Test
    @DisplayName("Un administrador puede cerrar el turno de otro usuario")
    void deberiaCerrarTurnoUnAdministrador() {
        UUID turnoId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, UUID.randomUUID(), "50.00");
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(UUID.randomUUID(), "Administrador")));
        when(turnoRepository.save(any(TurnoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);
        TurnoCaja cerrado = useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("50.00"));

        assertEquals(EstadoTurnoCaja.CERRADO, cerrado.getEstado());
    }

    @Test
    @DisplayName("Otro cajero no puede cerrar un turno ajeno")
    void deberiaRechazarCierreDeTurnoAjeno() {
        UUID turnoId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, UUID.randomUUID(), "100.00");
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(UUID.randomUUID(), "Cajero")));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);

        assertThrows(AccesoDenegadoException.class,
                () -> useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("100.00")));
        assertTrue(turno.estaAbierto());
        verify(turnoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cerrar un turno inexistente lanza 404")
    void deberiaRechazarCierreDeTurnoInexistente() {
        UUID turnoId = UUID.randomUUID();
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.empty());

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);

        assertThrows(TurnoCajaNoEncontradoException.class,
                () -> useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("No se puede cerrar un turno ya cerrado")
    void deberiaRechazarCierreDeTurnoCerrado() {
        UUID turnoId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, usuarioId, "100.00");
        turno.cerrar(new BigDecimal("100.00"), new BigDecimal("100.00"), LocalDateTime.now());
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(usuarioId, "Cajero")));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("100.00")));
        verify(turnoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cerrar con monto real negativo se rechaza sin persistir")
    void deberiaRechazarMontoFinalRealNegativo() {
        UUID turnoId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TurnoCaja turno = turnoAbierto(turnoId, usuarioId, "100.00");
        when(turnoRepository.findById(turnoId)).thenReturn(Optional.of(turno));
        when(usuarioRepository.findByEmail("usuario@pos.local"))
                .thenReturn(Optional.of(usuario(usuarioId, "Cajero")));

        CerrarTurnoCajaUseCase useCase = new CerrarTurnoCajaUseCase(turnoRepository, usuarioRepository, pagoRepository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.cerrar(turnoId, "usuario@pos.local", new BigDecimal("-1")));
        verify(turnoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Buscar turnos valida el estado y limita la paginación")
    void deberiaValidarFiltroYPaginacion() {
        ConsultarTurnosCajaUseCase useCase = new ConsultarTurnosCajaUseCase(turnoRepository);

        assertThrows(IllegalArgumentException.class, () -> useCase.buscar("pausado", 0, 20));

        useCase.buscar(" abierto ", -3, 500);
        verify(turnoRepository).buscar(EstadoTurnoCaja.ABIERTO, 0, 100);
    }
}
