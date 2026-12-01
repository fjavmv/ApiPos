package com.pos.api.web.mapper;

import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.ProductoRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada: convierte {@link ProductoRequest} en el modelo de dominio.
 * Solo traslada los ids de categoría, marca y proveedor; la existencia de esas
 * referencias se valida en la capa de aplicación.
 */
@Component
public class ProductoRequestMapper {
    /** Convierte el DTO en dominio; devuelve {@code null} si el request es nulo. */
    public Producto toDomain(ProductoRequest request) {
        if (request == null) {
            return null;
        }
        Producto domain = new Producto();
        domain.setSku(request.sku());
        domain.setCodigoBarras(request.codigoBarras());
        domain.setNombre(request.nombre());
        domain.setDescripcion(request.descripcion());

        Categoria categoria = new Categoria();
        categoria.setCategoriaId(request.categoriaId());
        domain.setCategoria(categoria);

        if(request.marcaId() != null) {
            Marca marca = new Marca();
            marca.setMarcaId(request.marcaId());
            domain.setMarca(marca);
        }
        if(request.proveedorId() != null) {
            Proveedor proveedor = new Proveedor();
            proveedor.setProveedorId(request.proveedorId());
            domain.setProveedor(proveedor);
        }
        domain.setPresentacion(request.presentacion());
        domain.setPrecioCompra(request.precioCompra());
        domain.setPrecioVenta(request.precioVenta());
        domain.setTasaImpuesto(request.tasaImpuesto());
        domain.setStockActual(request.stockActual());
        domain.setStockMinimo(request.stockMinimo());
        domain.setDescuentoPorcentaje(request.descuentoPorcentaje());
        domain.setMostrarEnPos(request.mostrarEnPos());
        domain.setEstaActivo(request.estaActivo());
        return domain;
    }

}
