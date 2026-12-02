package com.pos.api.application.usecase;

import com.pos.api.application.validation.ProductoReferenciaValidator;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.domain.exception.ProductoDuplicadoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar un producto.
 * Valida las referencias de catálogo, la unicidad de SKU y código de barras,
 * activa el producto para el POS y delega la persistencia en el puerto de dominio.
 */
@Service
public class CrearProductoUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearProductoUseCase.class);

    private final IProductoDomainRepositoryPort repository;
    private final ProductoReferenciaValidator referenciaValidator;

    public CrearProductoUseCase(IProductoDomainRepositoryPort repository,
                                ProductoReferenciaValidator referenciaValidator) {
        this.repository = repository;
        this.referenciaValidator = referenciaValidator;
    }

    /**
     * Crea el producto recibido.
     *
     * @param producto modelo de dominio construido por el mapper web
     * @return producto persistido, con id y auditoría generados
     * @throws ProductoDuplicadoException si el SKU o el código de barras ya existen
     */
    public Producto execute(Producto producto) {
        log.info("Ejecutando caso de uso: crear producto nombre='{}'", producto.getNombre());
        referenciaValidator.validar(producto);
        if (repository.existsBySku(producto.getSku())) {
            throw new ProductoDuplicadoException("Producto ya existe");
        }
        if (producto.getCodigoBarras() != null
                && !producto.getCodigoBarras().isBlank()
                && repository.existsByCodigoBarras(producto.getCodigoBarras())) {
            throw new ProductoDuplicadoException("Código de barras ya existe: " + producto.getCodigoBarras());
        }
        producto.setEstaActivo(true);
        producto.setMostrarEnPos(true);
        return repository.save(producto);

    }
}
