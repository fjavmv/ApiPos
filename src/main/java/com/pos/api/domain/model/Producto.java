package com.pos.api.domain.model;


import java.math.BigDecimal;
import java.util.UUID;

/**
 * Modelo de dominio de un producto del punto de venta.
 * Concentra las reglas de stock y se mantiene independiente de JPA y de la API REST.
 */
public class Producto extends BaseDomain {
    private UUID productoId;
    private String sku;
    private String codigoBarras;
    private String nombre;
    private String descripcion;

    // Relaciones como Objetos de Dominio
    private Categoria categoria;
    private Marca marca;
    private Proveedor proveedor;

    private String presentacion;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private BigDecimal tasaImpuesto;
    private Integer stockActual;
    private Integer stockMinimo;
    private BigDecimal descuentoPorcentaje;
    private Boolean mostrarEnPos;
    private Boolean estaActivo;

    /**
     * Indica si el stock actual alcanzó o está por debajo del mínimo.
     * Devuelve {@code false} si falta alguno de los dos valores para comparar.
     */
    public boolean necesitaReposicion() {
        if (stockActual == null || stockMinimo == null) {
            return false;
        }
        return stockActual <= stockMinimo;
    }

    /**
     * Suma unidades al stock disponible.
     *
     * @throws IllegalArgumentException si la cantidad no es positiva
     */
    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        stockActual = (stockActual == null ? 0 : stockActual) + cantidad;
    }

    /**
     * Descuenta unidades del stock disponible.
     *
     * @throws IllegalArgumentException si la cantidad no es positiva o supera el stock actual
     */
    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (stockActual == null || cantidad > stockActual) {
            throw new IllegalArgumentException("Stock insuficiente");
        }
        stockActual -= cantidad;
    }

    /**
     * Fija el stock disponible al valor contado durante un ajuste de inventario.
     *
     * @throws IllegalArgumentException si la cantidad es negativa o nula
     */
    public void ajustarStock(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        stockActual = cantidad;
    }

    public UUID getProductoId() {
        return productoId;
    }

    public void setProductoId(UUID productoId) {
        this.productoId = productoId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public BigDecimal getTasaImpuesto() {
        return tasaImpuesto;
    }

    public void setTasaImpuesto(BigDecimal tasaImpuesto) {
        this.tasaImpuesto = tasaImpuesto;
    }

    public Integer getStockActual() {
        return stockActual;
    }

    public void setStockActual(Integer stockActual) {
        this.stockActual = stockActual;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public BigDecimal getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public Boolean getMostrarEnPos() {
        return mostrarEnPos;
    }

    public void setMostrarEnPos(Boolean mostrarEnPos) {
        this.mostrarEnPos = mostrarEnPos;
    }

    public Boolean getEstaActivo() {
        return estaActivo;
    }

    public void setEstaActivo(Boolean estaActivo) {
        this.estaActivo = estaActivo;
    }
}
