package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ProveedorDuplicadoException;
import com.pos.api.domain.exception.ProveedorNoEncontradoException;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: actualizar un proveedor existente.
 */
@Service
public class ActualizarProveedorUseCase {
    private final IProveedorRepositoryPort repository;

    public ActualizarProveedorUseCase(IProveedorRepositoryPort repository) {
        this.repository = repository;
    }

    public Proveedor actualizar(UUID proveedorId, Proveedor cambios) {
        Proveedor existente = repository.findById(proveedorId)
                .orElseThrow(() -> new ProveedorNoEncontradoException(proveedorId));
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }
        String documentoFiscal = limpiar(cambios.getDocumentoFiscal());
        if (documentoFiscal != null
                && repository.existsByDocumentoFiscalAndProveedorIdNot(documentoFiscal, proveedorId)) {
            throw new ProveedorDuplicadoException(documentoFiscal);
        }
        existente.setNombre(cambios.getNombre().trim());
        existente.setDocumentoFiscal(documentoFiscal);
        existente.setDireccion(limpiar(cambios.getDireccion()));
        existente.setTelefono(limpiar(cambios.getTelefono()));
        existente.setEmail(limpiar(cambios.getEmail()));
        existente.setContacto(limpiar(cambios.getContacto()));
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return repository.save(existente);
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
