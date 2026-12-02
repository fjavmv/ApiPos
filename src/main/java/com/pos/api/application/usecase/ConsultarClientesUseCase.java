package com.pos.api.application.usecase;

import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.port.IClienteRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar clientes.
 */
@Service
public class ConsultarClientesUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarClientesUseCase.class);
    private static final int TAMANO_MAXIMO = 100;

    private final IClienteRepositoryPort repository;

    public ConsultarClientesUseCase(IClienteRepositoryPort repository) {
        this.repository = repository;
    }

    public Pagina<Cliente> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        String filtroSeguro = (filtro == null || filtro.isBlank()) ? null : filtro.trim();
        log.info("Buscando clientes filtro='{}' incluirInactivos={} pagina={} tamano={}",
                filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
        return repository.buscar(filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
    }

    public Optional<Cliente> byId(UUID clienteId) {
        return repository.findById(clienteId);
    }

    public Optional<Cliente> byDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            return Optional.empty();
        }
        return repository.findByDocumento(documento.trim().toUpperCase(Locale.ROOT));
    }
}
