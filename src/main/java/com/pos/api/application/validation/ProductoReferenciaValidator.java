package com.pos.api.application.validation;

import com.pos.api.domain.exception.CategoriaNoEncontradaException;
import com.pos.api.domain.exception.MarcaNoEncontradaException;
import com.pos.api.domain.exception.ProveedorNoEncontradoException;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.ICategoriaRepositoryPort;
import com.pos.api.domain.port.IMarcaRepositoryPort;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.springframework.stereotype.Component;

/**
 * Valida que las referencias de catálogo de un producto existan antes de persistirlo.
 * Evita que una FK inválida llegue a la base de datos y termine como error 500.
 */
@Component
public class ProductoReferenciaValidator {

    private final ICategoriaRepositoryPort categoriaRepository;
    private final IMarcaRepositoryPort marcaRepository;
    private final IProveedorRepositoryPort proveedorRepository;

    public ProductoReferenciaValidator(ICategoriaRepositoryPort categoriaRepository,
                                       IMarcaRepositoryPort marcaRepository,
                                       IProveedorRepositoryPort proveedorRepository) {
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    /**
     * Verifica categoría (obligatoria), marca y proveedor (opcionales).
     *
     * @throws IllegalArgumentException       si la categoría no viene informada
     * @throws CategoriaNoEncontradaException  si la categoría no existe
     * @throws MarcaNoEncontradaException      si la marca no existe
     * @throws ProveedorNoEncontradoException  si el proveedor no existe
     */
    public void validar(Producto producto) {
        if (producto.getCategoria() == null || producto.getCategoria().getCategoriaId() == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        if (!categoriaRepository.existsById(producto.getCategoria().getCategoriaId())) {
            throw new CategoriaNoEncontradaException(producto.getCategoria().getCategoriaId());
        }
        if (producto.getMarca() != null
                && producto.getMarca().getMarcaId() != null
                && !marcaRepository.existsById(producto.getMarca().getMarcaId())) {
            throw new MarcaNoEncontradaException(producto.getMarca().getMarcaId());
        }
        if (producto.getProveedor() != null
                && producto.getProveedor().getProveedorId() != null
                && !proveedorRepository.existsById(producto.getProveedor().getProveedorId())) {
            throw new ProveedorNoEncontradoException(producto.getProveedor().getProveedorId());
        }
    }
}
