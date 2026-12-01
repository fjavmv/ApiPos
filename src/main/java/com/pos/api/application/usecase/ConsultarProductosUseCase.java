package com.pos.api.application.usecase;

import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar productos.
 * Expone listados y búsquedas por id, SKU, código de barras o nombre.
 */
@Service
public class ConsultarProductosUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarProductosUseCase.class);

    private final IProductoDomainRepositoryPort repository;

    public ConsultarProductosUseCase(IProductoDomainRepositoryPort repository) {
        this.repository = repository;
    }

    /** Lista todos los productos registrados. */
    public List<Producto> execute() {
        log.info("Ejecutando caso de uso: listar productos");
        List<Producto> productos = repository.findAll();
        log.info("Se encontraron {} productos", productos.size());
        return productos;
    }
    /** Busca un producto por su identificador. */
    public Optional<Producto> byId(UUID productoId) {
        return repository.findByProductoId(productoId);
    }

    /** Busca un producto por su SKU. */
    public Optional<Producto> bySku(String sku) {
        return repository.findBySku(sku);
    }

    /** Busca un producto por su código de barras. */
    public Optional<Producto> byCodigoBarras(String codigoBarras) {
        return repository.findByCodigoBarras(codigoBarras);
    }

    /** Busca un producto por su nombre exacto. */
    public Optional<Producto> byNombre(String nombre) {
        return repository.findByNombre(nombre);
    }


}
