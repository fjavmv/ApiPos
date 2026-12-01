package com.pos.api.application.usecase;

import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: eliminar un producto mediante borrado lógico.
 * El adaptador de persistencia marca {@code estaActivo=false} en lugar de borrar la fila.
 */
@Service
public class EliminarProductoUseCase {
    private static final Logger logger = LoggerFactory.getLogger(EliminarProductoUseCase.class);
    private  final IProductoDomainRepositoryPort repository;

    public EliminarProductoUseCase(IProductoDomainRepositoryPort repository) {
        this.repository = repository;
    }

    /** Desactiva el producto indicado. */
    public void eliminar(UUID productoId) {
        logger.info("Eliminando producto {}", productoId);
        repository.eliminarProducto(productoId);
    }

}
