package com.pos.api.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entidad JPA de la tabla {@code productos}.
 *
 * <p>Las relaciones {@code @ManyToOne} usan carga diferida y {@code @JoinColumn}
 * para mapear las claves foráneas del esquema. La precisión y escala de los campos
 * monetarios coinciden con las columnas {@code numeric(10,2)} y {@code numeric(5,2)}.</p>
 */
@Entity
@Table(name = "productos")
public class ProductoEntity extends AuditableEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID productoId;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(name = "codigo_barras", unique = true, length = 50)
    private String codigoBarras;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaEntity categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marca_id")
    private MarcaEntity marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private ProveedorEntity proveedor;

    private String presentacion;

    @Column(name = "precio_compra", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioCompra;

    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "tasa_impuesto", nullable = false, precision = 5, scale = 2)
    private BigDecimal tasaImpuesto;

    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(name = "descuento_porcentaje", precision = 5, scale = 2)
    private BigDecimal descuentoPorcentaje;

    @Column(name = "mostrar_en_pos", nullable = false)
    private Boolean mostrarEnPos;

    @Column(name = "esta_activo", nullable = false)
    private Boolean estaActivo;

    public ProductoEntity() {}

    public ProductoEntity(UUID productoId, String sku, String codigoBarras, String nombre, String descripcion, CategoriaEntity categoria, MarcaEntity marca, ProveedorEntity proveedor, String presentacion, BigDecimal precioCompra, BigDecimal precioVenta, BigDecimal tasaImpuesto, Integer stockActual, Integer stockMinimo, BigDecimal descuentoPorcentaje, Boolean mostrarEnPos, Boolean estaActivo) {
        this.productoId = productoId;
        this.sku = sku;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.marca = marca;
        this.proveedor = proveedor;
        this.presentacion = presentacion;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.tasaImpuesto = tasaImpuesto;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.descuentoPorcentaje = descuentoPorcentaje;
        this.mostrarEnPos = mostrarEnPos;
        this.estaActivo = estaActivo;
    }

    // --- GETTERS Y SETTERS ---


    public UUID getProductoId() {
        return productoId;
    }

    public void setProductoId(UUID productoId) {
        this.productoId = productoId;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public CategoriaEntity getCategoria() { return categoria; }
    public void setCategoria(CategoriaEntity categoria) { this.categoria = categoria; }

    public MarcaEntity getMarca() { return marca; }
    public void setMarca(MarcaEntity marca) { this.marca = marca; }

    public ProveedorEntity getProveedor() { return proveedor; }
    public void setProveedor(ProveedorEntity proveedor) { this.proveedor = proveedor; }

    public String getPresentacion() { return presentacion; }
    public void setPresentacion(String presentacion) { this.presentacion = presentacion; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public BigDecimal getTasaImpuesto() { return tasaImpuesto; }
    public void setTasaImpuesto(BigDecimal tasaImpuesto) { this.tasaImpuesto = tasaImpuesto; }

    public Integer getStockActual() { return stockActual; }
    public void setStockActual(Integer stockActual) { this.stockActual = stockActual; }

    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }

    public BigDecimal getDescuentoPorcentaje() { return descuentoPorcentaje; }
    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) { this.descuentoPorcentaje = descuentoPorcentaje; }

    public Boolean getMostrarEnPos() { return mostrarEnPos; }
    public void setMostrarEnPos(Boolean mostrarEnPos) { this.mostrarEnPos = mostrarEnPos; }

    public Boolean getEstaActivo() { return estaActivo; }
    public void setEstaActivo(Boolean estaActivo) { this.estaActivo = estaActivo; }

}
