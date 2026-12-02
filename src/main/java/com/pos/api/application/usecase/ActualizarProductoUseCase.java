package com.pos.api.application.usecase;

import com.pos.api.application.validation.ProductoReferenciaValidator;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.domain.exception.ProductoDuplicadoException;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso: actualizar un producto existente.
 * Verifica la existencia del registro, las referencias de catálogo y que
 * SKU/código de barras no pertenezcan a otro producto antes de copiar los datos.
 */
@Service
public class ActualizarProductoUseCase {
    private final IProductoDomainRepositoryPort repository;
    private final ProductoReferenciaValidator referenciaValidator;

    public ActualizarProductoUseCase(IProductoDomainRepositoryPort repository,
                                     ProductoReferenciaValidator referenciaValidator) {
        this.repository = repository;
        this.referenciaValidator = referenciaValidator;
    }

    /**
     * Actualiza los datos mutables del producto indicado.
     * Conserva el identificador y la fecha de alta del registro original.
     *
     * @param productoId         identificador del producto a modificar
     * @param productoActualizado datos de entrada mapeados desde el DTO
     * @return producto actualizado
     * @throws ProductoNoEncontradoException si el id no existe
     * @throws ProductoDuplicadoException   si el SKU o el código de barras ya pertenecen a otro producto
     */
    public Producto actualizar(UUID productoId, Producto productoActualizado) {
        Producto existe = repository.findByProductoId(productoId)
                .orElseThrow(()-> new ProductoNoEncontradoException("No existe el producto con el id: " + productoId));
        referenciaValidator.validar(productoActualizado);
        if (repository.existsBySkuAndProductoIdNot(productoActualizado.getSku(), productoId)) {
            throw new ProductoDuplicadoException("SKU ya registrado: " + productoActualizado.getSku());
        }
        if(productoActualizado.getCodigoBarras() != null
        && !productoActualizado.getCodigoBarras().isBlank()
        && repository.existsByCodigoBarrasAndProductoIdNot(productoActualizado.getCodigoBarras(), productoId)) {
            throw new ProductoDuplicadoException(productoActualizado.getCodigoBarras() + " Codigo de barra ya registrado.");
        }
        existe.setSku(productoActualizado.getSku());
        existe.setCodigoBarras(productoActualizado.getCodigoBarras());
        existe.setNombre(productoActualizado.getNombre());
        existe.setDescripcion(productoActualizado.getDescripcion());
        existe.setCategoria(productoActualizado.getCategoria());
        existe.setMarca(productoActualizado.getMarca());
        existe.setProveedor(productoActualizado.getProveedor());
        existe.setPresentacion(productoActualizado.getPresentacion());
        existe.setPrecioCompra(productoActualizado.getPrecioCompra());
        existe.setPrecioVenta(productoActualizado.getPrecioVenta());
        existe.setTasaImpuesto(productoActualizado.getTasaImpuesto());
        existe.setStockActual(productoActualizado.getStockActual());
        existe.setStockMinimo(productoActualizado.getStockMinimo());
        existe.setDescuentoPorcentaje(productoActualizado.getDescuentoPorcentaje());
        existe.setMostrarEnPos(productoActualizado.getMostrarEnPos());
        existe.setEstaActivo(productoActualizado.getEstaActivo());
        return repository.save(existe);
    }


}
