package com.pos.api.application.usecase;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import com.pos.api.domain.exception.TurnoCajaNoEncontradoException;
import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.exception.VentaNoEncontradaException;
import com.pos.api.domain.model.DetalleVenta;
import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.model.TipoMovimientoStock;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.model.Venta;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import com.pos.api.domain.port.IVentaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

/**
 * Caso de uso: anular una venta completada.
 * Solo un administrador puede hacerlo y únicamente si el turno de la venta sigue abierto.
 * Repone el stock y registra el ingreso en el Kardex dentro de la misma transacción.
 * No reintegra pagos: conserva el registro original para auditoría.
 */
@Service
public class AnularVentaUseCase {
    private static final Logger log = LoggerFactory.getLogger(AnularVentaUseCase.class);

    private final IVentaRepositoryPort ventaRepository;
    private final ITurnoCajaRepositoryPort turnoRepository;
    private final IUsuarioRepositoryPort usuarioRepository;
    private final IProductoDomainRepositoryPort productoRepository;
    private final IMovimientoStockRepositoryPort movimientoRepository;

    public AnularVentaUseCase(IVentaRepositoryPort ventaRepository,
                              ITurnoCajaRepositoryPort turnoRepository,
                              IUsuarioRepositoryPort usuarioRepository,
                              IProductoDomainRepositoryPort productoRepository,
                              IMovimientoStockRepositoryPort movimientoRepository) {
        this.ventaRepository = ventaRepository;
        this.turnoRepository = turnoRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public Venta anular(UUID ventaId, String email, String motivo) {
        if (ventaId == null) {
            throw new IllegalArgumentException("La venta es obligatoria.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de anulación es obligatorio.");
        }

        Venta venta = ventaRepository.findByIdParaActualizar(ventaId)
                .orElseThrow(() -> new VentaNoEncontradaException(ventaId));
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new UsuarioNoEncontradoException(email));
        if (!esAdministrador(usuario)) {
            throw new AccesoDenegadoException("Solo un administrador puede anular ventas.");
        }

        TurnoCaja turno = turnoRepository.findById(venta.getTurnoCajaId())
                .orElseThrow(() -> new TurnoCajaNoEncontradoException(venta.getTurnoCajaId()));
        if (!turno.estaAbierto()) {
            throw new IllegalArgumentException(
                    "Solo se pueden anular ventas de un turno de caja abierto.");
        }

        LocalDateTime fechaAnulacion = LocalDateTime.now();
        String motivoLimpio = motivo.trim();
        venta.anular(usuario.getUsuarioId(), motivoLimpio, fechaAnulacion);
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = productoRepository.findByProductoIdParaActualizar(detalle.getProductoId())
                    .orElseThrow(() -> new ProductoNoEncontradoException(
                            "No existe el producto con el id: " + detalle.getProductoId()));
            producto.agregarStock(detalle.getCantidad());
            productoRepository.save(producto);

            MovimientoStock movimiento = new MovimientoStock();
            movimiento.setProductoId(producto.getProductoId());
            movimiento.setTipo(TipoMovimientoStock.ENTRADA);
            movimiento.setCantidad(detalle.getCantidad());
            movimiento.setMotivo("Anulación " + venta.getNumeroTicket());
            movimiento.setUsuarioId(usuario.getUsuarioId());
            movimiento.setVentaId(venta.getVentaId());
            movimiento.validar();
            movimientoRepository.save(movimiento);
        }

        Venta anulada = ventaRepository.registrarAnulacion(
                ventaId, usuario.getUsuarioId(), motivoLimpio, fechaAnulacion);
        log.info("Venta anulada ticket='{}' por usuario='{}' motivo='{}'",
                venta.getNumeroTicket(), email, motivoLimpio);
        return anulada;
    }

    private boolean esAdministrador(Usuario usuario) {
        return usuario.getRol() != null
                && "Administrador".equalsIgnoreCase(usuario.getRol().getNombre());
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
