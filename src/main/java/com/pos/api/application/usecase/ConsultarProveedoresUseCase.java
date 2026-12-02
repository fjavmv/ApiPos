package com.pos.api.application.usecase;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar proveedores.
 */
@Service
public class ConsultarProveedoresUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarProveedoresUseCase.class);
    private static final int TAMANO_MAXIMO = 100;

    private final IProveedorRepositoryPort repository;

    public ConsultarProveedoresUseCase(IProveedorRepositoryPort repository) {
        this.repository = repository;
    }

    public Pagina<Proveedor> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        String filtroSeguro = (filtro == null || filtro.isBlank()) ? null : filtro.trim();
        log.info("Buscando proveedores filtro='{}' incluirInactivos={} pagina={} tamano={}",
                filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
        return repository.buscar(filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
    }

    public Optional<Proveedor> byId(UUID proveedorId) {
        return repository.findById(proveedorId);
    }
}
