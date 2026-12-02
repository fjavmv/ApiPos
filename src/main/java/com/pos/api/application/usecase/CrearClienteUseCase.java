package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ClienteDuplicadoException;
import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.port.IClienteRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Caso de uso: registrar un cliente.
 * Valida documento y nombre, evita documentos duplicados y deja el cliente activo.
 */
@Service
public class CrearClienteUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearClienteUseCase.class);

    private final IClienteRepositoryPort repository;

    public CrearClienteUseCase(IClienteRepositoryPort repository) {
        this.repository = repository;
    }

    public Cliente execute(Cliente cliente) {
        String documento = normalizarDocumento(cliente.getDocumento());
        if (repository.existsByDocumento(documento)) {
            throw new ClienteDuplicadoException(documento);
        }
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        cliente.setDocumento(documento);
        cliente.setNombre(cliente.getNombre().trim());
        cliente.setDireccion(limpiar(cliente.getDireccion()));
        cliente.setTelefono(limpiar(cliente.getTelefono()));
        cliente.setEmail(normalizarEmail(cliente.getEmail()));
        cliente.setEstaActivo(true);
        log.info("Creando cliente documento='{}' nombre='{}'", documento, cliente.getNombre());
        return repository.save(cliente);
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
