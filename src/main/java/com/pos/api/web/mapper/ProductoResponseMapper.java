package com.pos.api.web.mapper;

import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.web.dto.ProductoResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida: aplana el modelo de dominio a {@link ProductoResponse}.
 * Expone los ids y nombres de las relaciones para evitar consultas adicionales del cliente.
 */
@Component
public class ProductoResponseMapper {

    /** Convierte el dominio en DTO de respuesta; devuelve {@code null} si el dominio es nulo. */
    public ProductoResponse toResponse(Producto domain) {
        if (domain == null) {return null;}
        Categoria categoria = domain.getCategoria();
        Marca marca = domain.getMarca();
        Proveedor proveedor = domain.getProveedor();
        return new ProductoResponse(
                domain.getProductoId(),
                domain.getSku(),
                domain.getCodigoBarras(),
                domain.getNombre(),
                domain.getDescripcion(),
                categoria != null? categoria.getCategoriaId() : null,
                categoria != null? categoria.getNombre() : null,
                marca !=null? marca.getMarcaId(): null,
                marca !=null? marca.getNombre(): null,
                proveedor !=null? proveedor.getProveedorId() : null,
                proveedor !=null? proveedor.getNombre() : null,
                domain.getPresentacion(),
                domain.getPrecioCompra(),
                domain.getPrecioVenta(),
                domain.getTasaImpuesto(),
                domain.getStockActual(),
                domain.getStockMinimo(),
                domain.getDescuentoPorcentaje(),
                domain.getMostrarEnPos(),
                domain.getEstaActivo(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );

    }
}
