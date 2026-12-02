package com.pos.api.web.mapper;

import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.ProductoCreateRequest;
import com.pos.api.web.dto.ProductoUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de entrada: convierte los DTOs de producto en el modelo de dominio.
 * Solo traslada los ids de categoría, marca y proveedor; la existencia de esas
 * referencias se valida en la capa de aplicación.
 */
@Component
public class ProductoRequestMapper {

    /** Convierte el DTO de creación y fuerza el producto a activo y visible en el POS. */
    public Producto toDomain(ProductoCreateRequest request) {
        if (request == null) {
            return null;
        }
        Producto domain = new Producto();
        domain.setSku(request.sku());
        domain.setCodigoBarras(request.codigoBarras());
        domain.setNombre(request.nombre());
        domain.setDescripcion(request.descripcion());
        domain.setCategoria(categoria(request.categoriaId()));
        domain.setMarca(marca(request.marcaId()));
        domain.setProveedor(proveedor(request.proveedorId()));
        domain.setPresentacion(request.presentacion());
        domain.setPrecioCompra(request.precioCompra());
        domain.setPrecioVenta(request.precioVenta());
        domain.setTasaImpuesto(request.tasaImpuesto());
        domain.setStockActual(request.stockActual());
        domain.setStockMinimo(request.stockMinimo());
        domain.setDescuentoPorcentaje(request.descuentoPorcentaje());
        domain.setMostrarEnPos(true);
        domain.setEstaActivo(true);
        return domain;
    }

    /** Convierte el DTO de actualización; los flags omitidos toman el valor {@code true}. */
    public Producto toDomain(ProductoUpdateRequest request) {
        if (request == null) {
            return null;
        }
        Producto domain = new Producto();
        domain.setSku(request.sku());
        domain.setCodigoBarras(request.codigoBarras());
        domain.setNombre(request.nombre());
        domain.setDescripcion(request.descripcion());
        domain.setCategoria(categoria(request.categoriaId()));
        domain.setMarca(marca(request.marcaId()));
        domain.setProveedor(proveedor(request.proveedorId()));
        domain.setPresentacion(request.presentacion());
        domain.setPrecioCompra(request.precioCompra());
        domain.setPrecioVenta(request.precioVenta());
        domain.setTasaImpuesto(request.tasaImpuesto());
        domain.setStockActual(request.stockActual());
        domain.setStockMinimo(request.stockMinimo());
        domain.setDescuentoPorcentaje(request.descuentoPorcentaje());
        domain.setMostrarEnPos(request.mostrarEnPos() == null || request.mostrarEnPos());
        domain.setEstaActivo(request.estaActivo() == null || request.estaActivo());
        return domain;
    }

    private Categoria categoria(java.util.UUID categoriaId) {
        Categoria categoria = new Categoria();
        categoria.setCategoriaId(categoriaId);
        return categoria;
    }

    private Marca marca(java.util.UUID marcaId) {
        if (marcaId == null) {
            return null;
        }
        Marca marca = new Marca();
        marca.setMarcaId(marcaId);
        return marca;
    }

    private Proveedor proveedor(java.util.UUID proveedorId) {
        if (proveedorId == null) {
            return null;
        }
        Proveedor proveedor = new Proveedor();
        proveedor.setProveedorId(proveedorId);
        return proveedor;
    }
}
