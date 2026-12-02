package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.ProductoMasVendido;
import com.pos.api.domain.model.ProductoStockBajo;
import com.pos.api.domain.model.ResumenVentas;
import com.pos.api.domain.model.ResumenVentasPorMetodoPago;
import com.pos.api.domain.port.IReporteRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.ProductoEntity;
import com.pos.api.infrastructure.persistence.irepository.IDetalleVentaJpaRepository;
import com.pos.api.infrastructure.persistence.irepository.IPagoJpaRepository;
import com.pos.api.infrastructure.persistence.irepository.IProductoJpaRepository;
import com.pos.api.infrastructure.persistence.irepository.IVentaJpaRepository;
import com.pos.api.infrastructure.persistence.projection.ProductoMasVendidoProjection;
import com.pos.api.infrastructure.persistence.projection.ResumenVentasPorMetodoPagoProjection;
import com.pos.api.infrastructure.persistence.projection.ResumenVentasProjection;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Adaptador de persistencia que ejecuta las consultas agregadas de reportes.
 * Normaliza los montos a dos decimales para que la API sea consistente.
 */
@Component
public class ReporteRepositoryAdapter implements IReporteRepositoryPort {

    private final IVentaJpaRepository ventaRepository;
    private final IPagoJpaRepository pagoRepository;
    private final IDetalleVentaJpaRepository detalleVentaRepository;
    private final IProductoJpaRepository productoRepository;

    public ReporteRepositoryAdapter(IVentaJpaRepository ventaRepository,
                                    IPagoJpaRepository pagoRepository,
                                    IDetalleVentaJpaRepository detalleVentaRepository,
                                    IProductoJpaRepository productoRepository) {
        this.ventaRepository = ventaRepository;
        this.pagoRepository = pagoRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenVentas resumenVentas(LocalDateTime desde, LocalDateTime hasta) {
        ResumenVentasProjection resumen = ventaRepository.resumenVentas(desde, hasta);
        return new ResumenVentas(
                cantidad(resumen == null ? null : resumen.getCantidadVentas()),
                moneda(resumen == null ? null : resumen.getSubtotal()),
                moneda(resumen == null ? null : resumen.getTotalDescuentos()),
                moneda(resumen == null ? null : resumen.getTotalImpuestos()),
                moneda(resumen == null ? null : resumen.getTotal())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumenVentasPorMetodoPago> ventasPorMetodoPago(LocalDateTime desde,
                                                                LocalDateTime hasta) {
        return pagoRepository.resumenPorMetodoPago(desde, hasta).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoMasVendido> productosMasVendidos(LocalDateTime desde,
                                                         LocalDateTime hasta,
                                                         int limite) {
        return detalleVentaRepository
                .productosMasVendidos(desde, hasta, PageRequest.of(0, limite))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoStockBajo> stockBajo() {
        return productoRepository.buscarStockBajo().stream()
                .map(this::toDomain)
                .toList();
    }

    private ResumenVentasPorMetodoPago toDomain(ResumenVentasPorMetodoPagoProjection p) {
        return new ResumenVentasPorMetodoPago(
                p.getMetodoPagoId(),
                p.getMetodoPago(),
                cantidad(p.getCantidadPagos()),
                moneda(p.getTotal())
        );
    }

    private ProductoMasVendido toDomain(ProductoMasVendidoProjection p) {
        return new ProductoMasVendido(
                p.getProductoId(),
                p.getSku(),
                p.getNombre(),
                cantidad(p.getCantidadVendida()),
                moneda(p.getTotalVendido())
        );
    }

    private ProductoStockBajo toDomain(ProductoEntity p) {
        int stockActual = cantidad(p.getStockActual());
        int stockMinimo = cantidad(p.getStockMinimo());
        return new ProductoStockBajo(
                p.getProductoId(),
                p.getSku(),
                p.getNombre(),
                stockActual,
                stockMinimo,
                Math.max(0, stockMinimo - stockActual)
        );
    }

    private long cantidad(Long valor) {
        return valor == null ? 0L : valor;
    }

    private int cantidad(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private BigDecimal moneda(BigDecimal valor) {
        return valor == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : valor.setScale(2, RoundingMode.HALF_UP);
    }
}
