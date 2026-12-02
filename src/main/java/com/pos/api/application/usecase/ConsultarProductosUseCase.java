package com.pos.api.application.usecase;

import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso: consultar productos.
 * Expone listados paginados con búsqueda y búsquedas exactas por id, SKU,
 * código de barras o nombre.
 */
@Service
public class ConsultarProductosUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConsultarProductosUseCase.class);

    private static final int TAMANO_MAXIMO = 100;

    private final IProductoDomainRepositoryPort repository;

    public ConsultarProductosUseCase(IProductoDomainRepositoryPort repository) {
        this.repository = repository;
    }

    /**
     * Busca productos de forma paginada.
     * Normaliza página y tamaño para evitar valores fuera de rango.
     *
     * @param filtro           texto libre para nombre, SKU o código de barras; puede ser nulo
     * @param incluirInactivos {@code true} para incluir productos desactivados
     * @param pagina           página solicitada (desde 0)
     * @param tamano           tamaño solicitado (se limita a 100)
     */
    public Pagina<Producto> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        String filtroSeguro = (filtro == null || filtro.isBlank()) ? null : filtro.trim();
        log.info("Buscando productos filtro='{}' incluirInactivos={} pagina={} tamano={}",
                filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
        return repository.buscar(filtroSeguro, incluirInactivos, paginaSegura, tamanoSeguro);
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
