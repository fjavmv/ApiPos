package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ClienteDuplicadoException;
import com.pos.api.domain.exception.ClienteNoEncontradoException;
import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.port.IClienteRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

/**
 * Caso de uso: actualizar un cliente existente.
 */
@Service
public class ActualizarClienteUseCase {
    private final IClienteRepositoryPort repository;

    public ActualizarClienteUseCase(IClienteRepositoryPort repository) {
        this.repository = repository;
    }

    public Cliente actualizar(UUID clienteId, Cliente cambios) {
        Cliente existente = repository.findById(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
        String documento = normalizarDocumento(cambios.getDocumento());
        if (repository.existsByDocumentoAndClienteIdNot(documento, clienteId)) {
            throw new ClienteDuplicadoException(documento);
        }
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        existente.setDocumento(documento);
        existente.setNombre(cambios.getNombre().trim());
        existente.setDireccion(limpiar(cambios.getDireccion()));
        existente.setTelefono(limpiar(cambios.getTelefono()));
        existente.setEmail(normalizarEmail(cambios.getEmail()));
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return repository.save(existente);
    }

    private String normalizarDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del cliente es obligatorio.");
        }
        return documento.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarEmail(String email) {
        return (email == null || email.isBlank()) ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
