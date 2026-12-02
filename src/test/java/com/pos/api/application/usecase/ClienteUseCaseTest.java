package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ClienteDuplicadoException;
import com.pos.api.domain.exception.ClienteNoEncontradoException;
import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.port.IClienteRepositoryPort;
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
 * Pruebas unitarias de los casos de uso de clientes.
 * Aíslan la persistencia con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ClienteUseCaseTest {

    @Mock
    private IClienteRepositoryPort repository;

    private Cliente cliente(String documento, String nombre) {
        Cliente cliente = new Cliente(documento, nombre);
        cliente.setDireccion("  Av. Siempre Viva 742  ");
        cliente.setTelefono("  +54 11 5555-5555  ");
        cliente.setEmail("  CLIENTE@POS.LOCAL  ");
        return cliente;
    }

    @Test
    @DisplayName("Crear un cliente normaliza documento, nombre, email y campos opcionales")
    void deberiaCrearClienteNormalizadoYActivo() {
        when(repository.existsByDocumento("ABC123")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        CrearClienteUseCase useCase = new CrearClienteUseCase(repository);

        Cliente creado = useCase.execute(cliente("  abc123  ", "  Javier Pérez  "));

        assertEquals("ABC123", creado.getDocumento());
        assertEquals("Javier Pérez", creado.getNombre());
        assertEquals("cliente@pos.local", creado.getEmail());
        assertEquals("Av. Siempre Viva 742", creado.getDireccion());
        assertEquals("+54 11 5555-5555", creado.getTelefono());
        assertTrue(creado.getEstaActivo());
        verify(repository).save(creado);
    }

    @Test
    @DisplayName("Crear un cliente sin documento se rechaza antes de consultar la persistencia")
    void deberiaRechazarClienteSinDocumento() {
        CrearClienteUseCase useCase = new CrearClienteUseCase(repository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(cliente("   ", "Javier Pérez")));
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Crear un cliente con documento duplicado lanza 409")
    void deberiaRechazarDocumentoDuplicado() {
        when(repository.existsByDocumento("ABC123")).thenReturn(true);
        CrearClienteUseCase useCase = new CrearClienteUseCase(repository);

        assertThrows(ClienteDuplicadoException.class,
                () -> useCase.execute(cliente("abc123", "Javier Pérez")));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar un cliente inexistente lanza 404")
    void deberiaRechazarActualizacionDeClienteInexistente() {
        UUID clienteId = UUID.randomUUID();
        when(repository.findById(clienteId)).thenReturn(Optional.empty());
        ActualizarClienteUseCase useCase = new ActualizarClienteUseCase(repository);

        assertThrows(ClienteNoEncontradoException.class,
                () -> useCase.actualizar(clienteId, cliente("ABC123", "Javier")));
    }

    @Test
    @DisplayName("Actualizar un cliente conserva el estado cuando no se envía estaActivo")
    void deberiaConservarEstadoAlActualizar() {
        UUID clienteId = UUID.randomUUID();
        Cliente existente = cliente("ABC123", "Javier");
        existente.setClienteId(clienteId);
        existente.setEstaActivo(true);
        Cliente cambios = cliente("ABC123", "Javier Pérez");
        cambios.setEstaActivo(null);
        when(repository.findById(clienteId)).thenReturn(Optional.of(existente));
        when(repository.existsByDocumentoAndClienteIdNot("ABC123", clienteId)).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        ActualizarClienteUseCase useCase = new ActualizarClienteUseCase(repository);

        Cliente actualizado = useCase.actualizar(clienteId, cambios);

        assertEquals("Javier Pérez", actualizado.getNombre());
        assertTrue(actualizado.getEstaActivo());
    }

    @Test
    @DisplayName("Actualizar con un documento usado por otro cliente lanza 409")
    void deberiaRechazarDocumentoDuplicadoAlActualizar() {
        UUID clienteId = UUID.randomUUID();
        Cliente existente = cliente("ABC123", "Javier");
        existente.setClienteId(clienteId);
        when(repository.findById(clienteId)).thenReturn(Optional.of(existente));
        when(repository.existsByDocumentoAndClienteIdNot("XYZ999", clienteId)).thenReturn(true);
        ActualizarClienteUseCase useCase = new ActualizarClienteUseCase(repository);

        assertThrows(ClienteDuplicadoException.class,
                () -> useCase.actualizar(clienteId, cliente("xyz999", "Javier")));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Buscar por documento normaliza el valor recibido")
    void deberiaNormalizarDocumentoEnLaBusqueda() {
        ConsultarClientesUseCase useCase = new ConsultarClientesUseCase(repository);
        when(repository.findByDocumento("ABC123")).thenReturn(Optional.of(cliente("ABC123", "Javier")));

        Optional<Cliente> encontrado = useCase.byDocumento("  abc123  ");

        assertTrue(encontrado.isPresent());
        verify(repository).findByDocumento("ABC123");
    }

    @Test
    @DisplayName("Buscar por documento en blanco no consulta la persistencia")
    void deberiaIgnorarDocumentoEnBlanco() {
        ConsultarClientesUseCase useCase = new ConsultarClientesUseCase(repository);

        assertTrue(useCase.byDocumento("   ").isEmpty());
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Eliminar delega el borrado lógico al repositorio")
    void deberiaEliminarCliente() {
        UUID clienteId = UUID.randomUUID();
        EliminarClienteUseCase useCase = new EliminarClienteUseCase(repository);

        useCase.eliminar(clienteId);

        verify(repository).eliminar(clienteId);
    }
}
