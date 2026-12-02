package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ProveedorDuplicadoException;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar un proveedor.
 * Valida el nombre, evita documentos fiscales duplicados y deja el proveedor activo.
 */
@Service
public class CrearProveedorUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearProveedorUseCase.class);

    private final IProveedorRepositoryPort repository;

    public CrearProveedorUseCase(IProveedorRepositoryPort repository) {
        this.repository = repository;
    }

    public Proveedor execute(Proveedor proveedor) {
        if (proveedor.getNombre() == null || proveedor.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }
        String documentoFiscal = limpiar(proveedor.getDocumentoFiscal());
        if (documentoFiscal != null && repository.existsByDocumentoFiscal(documentoFiscal)) {
            throw new ProveedorDuplicadoException(documentoFiscal);
        }
        proveedor.setNombre(proveedor.getNombre().trim());
        proveedor.setDocumentoFiscal(documentoFiscal);
        proveedor.setDireccion(limpiar(proveedor.getDireccion()));
        proveedor.setTelefono(limpiar(proveedor.getTelefono()));
        proveedor.setEmail(limpiar(proveedor.getEmail()));
        proveedor.setContacto(limpiar(proveedor.getContacto()));
        proveedor.setEstaActivo(true);
        log.info("Creando proveedor nombre='{}'", proveedor.getNombre());
        return repository.save(proveedor);
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
