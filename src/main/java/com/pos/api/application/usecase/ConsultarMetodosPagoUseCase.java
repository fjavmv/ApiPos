package com.pos.api.application.usecase;

import com.pos.api.domain.model.MetodoPago;
import com.pos.api.domain.port.IMetodoPagoRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Caso de uso: consultar el catálogo de métodos de pago activos.
 */
@Service
public class ConsultarMetodosPagoUseCase {

    private final IMetodoPagoRepositoryPort repository;

    public ConsultarMetodosPagoUseCase(IMetodoPagoRepositoryPort repository) {
        this.repository = repository;
    }

    public List<MetodoPago> listarActivos() {
        return repository.listarActivos();
    }
}
