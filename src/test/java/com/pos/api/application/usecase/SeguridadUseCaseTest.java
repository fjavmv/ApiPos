package com.pos.api.application.usecase;

import com.pos.api.domain.exception.RolDuplicadoException;
import com.pos.api.domain.exception.RolNoEncontradoException;
import com.pos.api.domain.exception.UsuarioDuplicadoException;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPasswordHasherPort;
import com.pos.api.domain.port.IRolRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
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
 * Pruebas unitarias de roles y usuarios.
 * Aíslan la persistencia y el hashing con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class SeguridadUseCaseTest {

    @Mock
    private IUsuarioRepositoryPort usuarioRepository;
    @Mock
    private IRolRepositoryPort rolRepository;
    @Mock
    private IPasswordHasherPort passwordHasher;

    private Rol rol(UUID rolId, String nombre, boolean activo) {
        Rol rol = new Rol();
        rol.setRolId(rolId);
        rol.setNombre(nombre);
        rol.setEstaActivo(activo);
        return rol;
    }

    private Usuario usuario(String nombre, String email, UUID rolId) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setRol(rol(rolId, null, true));
        return usuario;
    }

    @Test
    @DisplayName("Crear un usuario normaliza el email y guarda la contraseña hasheada")
    void deberiaCrearUsuarioConPasswordHasheada() {
        UUID rolId = UUID.randomUUID();
        Rol administrador = rol(rolId, "Administrador", true);
        when(usuarioRepository.existsByEmail("javier@pos.local")).thenReturn(false);
        when(rolRepository.findById(rolId)).thenReturn(Optional.of(administrador));
        when(passwordHasher.hash("secreto123")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearUsuarioUseCase useCase = new CrearUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);
        Usuario creado = useCase.execute(
                usuario("  Javier Pérez  ", "  JAVIER@POS.LOCAL ", rolId),
                "secreto123");

        assertEquals("Javier Pérez", creado.getNombre());
        assertEquals("javier@pos.local", creado.getEmail());
        assertEquals("$2a$hash", creado.getPasswordHash());
        assertEquals(administrador, creado.getRol());
        assertTrue(creado.getEstaActivo());
    }

    @Test
    @DisplayName("Crear un usuario con email duplicado lanza 409")
    void deberiaRechazarEmailDuplicado() {
        when(usuarioRepository.existsByEmail("javier@pos.local")).thenReturn(true);
        CrearUsuarioUseCase useCase = new CrearUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);

        assertThrows(UsuarioDuplicadoException.class,
                () -> useCase.execute(usuario("Javier", "javier@pos.local", UUID.randomUUID()), "secreto123"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear un usuario con un rol inexistente lanza 404")
    void deberiaRechazarRolInexistente() {
        UUID rolId = UUID.randomUUID();
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(rolRepository.findById(rolId)).thenReturn(Optional.empty());
        CrearUsuarioUseCase useCase = new CrearUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);

        assertThrows(RolNoEncontradoException.class,
                () -> useCase.execute(usuario("Javier", "javier@pos.local", rolId), "secreto123"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear un usuario con un rol inactivo se rechaza con 400")
    void deberiaRechazarRolInactivo() {
        UUID rolId = UUID.randomUUID();
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(rolRepository.findById(rolId)).thenReturn(Optional.of(rol(rolId, "Cajero", false)));
        CrearUsuarioUseCase useCase = new CrearUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(usuario("Javier", "javier@pos.local", rolId), "secreto123"));
    }

    @Test
    @DisplayName("Crear un usuario con contraseña corta se rechaza antes de tocar la persistencia")
    void deberiaRechazarPasswordCorta() {
        CrearUsuarioUseCase useCase = new CrearUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(usuario("Javier", "javier@pos.local", UUID.randomUUID()), "corta"));
        verifyNoInteractions(usuarioRepository, rolRepository, passwordHasher);
    }

    @Test
    @DisplayName("Actualizar sin contraseña conserva el hash anterior")
    void deberiaConservarPasswordCuandoNoSeEnvia() {
        UUID usuarioId = UUID.randomUUID();
        UUID rolId = UUID.randomUUID();
        Rol cajero = rol(rolId, "Cajero", true);
        Usuario existente = usuario("Javier", "javier@pos.local", rolId);
        existente.setUsuarioId(usuarioId);
        existente.setPasswordHash("$2a$anterior");
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByEmailAndUsuarioIdNot("javier@pos.local", usuarioId)).thenReturn(false);
        when(rolRepository.findById(rolId)).thenReturn(Optional.of(cajero));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        ActualizarUsuarioUseCase useCase = new ActualizarUsuarioUseCase(usuarioRepository, rolRepository, passwordHasher);
        Usuario actualizado = useCase.actualizar(
                usuarioId, usuario("Javier Pérez", "javier@pos.local", rolId), null);

        assertEquals("$2a$anterior", actualizado.getPasswordHash());
        assertEquals("Javier Pérez", actualizado.getNombre());
        assertEquals(cajero, actualizado.getRol());
        verify(passwordHasher, never()).hash(any());
    }

    @Test
    @DisplayName("Crear un rol normaliza el nombre y activa el registro")
    void deberiaCrearRolActivo() {
        when(rolRepository.existsByNombre("Cajero")).thenReturn(false);
        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearRolUseCase useCase = new CrearRolUseCase(rolRepository);
        Rol creado = useCase.execute(rol(null, "  Cajero  ", true));

        assertEquals("Cajero", creado.getNombre());
        assertTrue(creado.getEstaActivo());
    }

    @Test
    @DisplayName("Crear un rol con nombre duplicado lanza 409")
    void deberiaRechazarRolDuplicado() {
        when(rolRepository.existsByNombre("Cajero")).thenReturn(true);
        CrearRolUseCase useCase = new CrearRolUseCase(rolRepository);

        assertThrows(RolDuplicadoException.class, () -> useCase.execute(rol(null, "Cajero", true)));
        verify(rolRepository, never()).save(any());
    }
}
