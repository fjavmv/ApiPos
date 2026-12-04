package com.pos.api.application.usecase;

import com.pos.api.application.command.CrearVentaCommand;
import com.pos.api.domain.exception.ClienteNoEncontradoException;
import com.pos.api.domain.exception.MetodoPagoNoEncontradoException;
import com.pos.api.domain.exception.ProductoNoEncontradoException;
import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.*;
import com.pos.api.domain.port.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Caso de uso: registrar una venta completa.
 *
 * <p>Calcula precios y totales en el servidor, valida stock y pagos, descuenta el inventario
 * y registra la salida en el Kardex dentro de una única transacción. Si cualquier paso falla,
 * no se guarda nada.</p>
 */
@Service
public class CrearVentaUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearVentaUseCase.class);
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final IVentaRepositoryPort ventaRepository;
    private final IProductoDomainRepositoryPort productoRepository;
    private final IClienteRepositoryPort clienteRepository;
    private final IUsuarioRepositoryPort usuarioRepository;
    private final ITurnoCajaRepositoryPort turnoRepository;
    private final IMetodoPagoRepositoryPort metodoPagoRepository;
    private final IMovimientoStockRepositoryPort movimientoRepository;

    public CrearVentaUseCase(IVentaRepositoryPort ventaRepository,
                             IProductoDomainRepositoryPort productoRepository,
                             IClienteRepositoryPort clienteRepository,
                             IUsuarioRepositoryPort usuarioRepository,
                             ITurnoCajaRepositoryPort turnoRepository,
                             IMetodoPagoRepositoryPort metodoPagoRepository,
                             IMovimientoStockRepositoryPort movimientoRepository) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.turnoRepository = turnoRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public Venta ejecutar(CrearVentaCommand command, String email) {
        validarCommand(command);

        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new UsuarioNoEncontradoException(email));
        TurnoCaja turno = turnoRepository.findAbierto()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No hay un turno de caja abierto para registrar la venta."));
        Cliente cliente = resolverCliente(command.clienteId());

        List<Producto> productos = new ArrayList<>();
        List<Integer> cantidades = new ArrayList<>();
        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDescuentos = BigDecimal.ZERO;
        BigDecimal totalImpuestos = BigDecimal.ZERO;
        Set<UUID> productosVistos = new HashSet<>();

        for (CrearVentaCommand.Item item : command.items()) {
            if (!productosVistos.add(item.productoId())) {
                throw new IllegalArgumentException(
                        "El producto está repetido en la venta: " + item.productoId());
            }
            Producto producto = productoRepository.findByProductoIdParaActualizar(item.productoId())
                    .orElseThrow(() -> new ProductoNoEncontradoException(
                            "No existe el producto con el id: " + item.productoId()));
            if (!Boolean.TRUE.equals(producto.getEstaActivo())) {
                throw new IllegalArgumentException("El producto está inactivo: " + producto.getNombre());
            }

            BigDecimal precio = escala(producto.getPrecioVenta());
            BigDecimal base = escala(precio.multiply(BigDecimal.valueOf(item.cantidad())));
            BigDecimal descuento = escala(base
                    .multiply(porcentaje(producto.getDescuentoPorcentaje()))
                    .divide(CIEN, 2, RoundingMode.HALF_UP));
            BigDecimal subtotalLinea = base.subtract(descuento);
            BigDecimal impuesto = escala(subtotalLinea
                    .multiply(porcentaje(producto.getTasaImpuesto()))
                    .divide(CIEN, 2, RoundingMode.HALF_UP));

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProductoId(producto.getProductoId());
            detalle.setProductoNombre(producto.getNombre());
            detalle.setProductoSku(producto.getSku());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precio);
            detalle.setDescuentoItem(descuento);
            detalle.setSubtotal(subtotalLinea);
            detalles.add(detalle);

            productos.add(producto);
            cantidades.add(item.cantidad());
            subtotal = subtotal.add(base);
            totalDescuentos = totalDescuentos.add(descuento);
            totalImpuestos = totalImpuestos.add(impuesto);
        }

        BigDecimal total = escala(subtotal.subtract(totalDescuentos).add(totalImpuestos));

        Map<UUID, MetodoPago> metodos = new HashMap<>();
        BigDecimal sumaPagos = BigDecimal.ZERO;
        for (CrearVentaCommand.Pago pago : command.pagos()) {
            MetodoPago metodo = metodos.computeIfAbsent(pago.metodoPagoId(), id ->
                    metodoPagoRepository.findById(id)
                            .orElseThrow(() -> new MetodoPagoNoEncontradoException(id)));
            if (!Boolean.TRUE.equals(metodo.getEstaActivo())) {
                throw new IllegalArgumentException(
                        "El método de pago está inactivo: " + metodo.getNombre());
            }
            BigDecimal montoPago = escala(pago.monto());
            if (esEfectivo(metodo)) {
                if (pago.montoRecibido() != null
                        && escala(pago.montoRecibido()).compareTo(montoPago) < 0) {
                    throw new IllegalArgumentException(
                            "El monto recibido no puede ser menor al monto del pago.");
                }
            } else if (pago.montoRecibido() != null
                    && escala(pago.montoRecibido()).compareTo(montoPago) != 0) {
                throw new IllegalArgumentException(
                        "Solo el efectivo puede generar cambio.");
            }
            sumaPagos = sumaPagos.add(montoPago);
        }
        if (escala(sumaPagos).compareTo(total) != 0) {
            throw new IllegalArgumentException(
                    "Los pagos deben sumar exactamente el total de la venta: " + total);
        }

        for (int i = 0; i < productos.size(); i++) {
            productos.get(i).descontarStock(cantidades.get(i));
        }

        long numero = ventaRepository.siguienteNumeroTicket();
        String numeroTicket = String.format(Locale.ROOT, "TICK-%06d", numero);
        Venta venta = construirVenta(numeroTicket, cliente, usuario, turno,
                subtotal, totalDescuentos, totalImpuestos, total, detalles, command.pagos(), metodos);
        venta.validarPagos();

        log.info("Registrando venta ticket='{}' usuario='{}' turno='{}' total={}",
                numeroTicket, email, turno.getTurnoCajaId(), total);

        productos.forEach(productoRepository::save);
        Venta guardada = ventaRepository.save(venta);
        for (int i = 0; i < productos.size(); i++) {
            MovimientoStock movimiento = new MovimientoStock();
            movimiento.setProductoId(productos.get(i).getProductoId());
            movimiento.setTipo(TipoMovimientoStock.SALIDA);
            movimiento.setCantidad(cantidades.get(i));
            movimiento.setMotivo("Venta " + guardada.getNumeroTicket());
            movimiento.setUsuarioId(usuario.getUsuarioId());
            movimiento.setVentaId(guardada.getVentaId());
            movimientoRepository.save(movimiento);
        }
        return guardada;
    }

    private Venta construirVenta(String numeroTicket,
                                 Cliente cliente,
                                 Usuario usuario,
                                 TurnoCaja turno,
                                 BigDecimal subtotal,
                                 BigDecimal totalDescuentos,
                                 BigDecimal totalImpuestos,
                                 BigDecimal total,
                                 List<DetalleVenta> detalles,
                                 List<CrearVentaCommand.Pago> pagos,
                                 Map<UUID, MetodoPago> metodos) {
        Venta venta = new Venta();
        venta.setNumeroTicket(numeroTicket);
        if (cliente != null) {
            venta.setClienteId(cliente.getClienteId());
            venta.setClienteNombre(cliente.getNombre());
            venta.setClienteDocumento(cliente.getDocumento());
        }
        venta.setUsuarioId(usuario.getUsuarioId());
        venta.setUsuarioNombre(usuario.getNombre());
        venta.setTurnoCajaId(turno.getTurnoCajaId());
        venta.setFechaVenta(LocalDateTime.now());
        venta.setSubtotal(escala(subtotal));
        venta.setTotalDescuentos(escala(totalDescuentos));
        venta.setTotalImpuestos(escala(totalImpuestos));
        venta.setTotal(total);
        venta.setEstado(EstadoVenta.COMPLETADA);
        detalles.forEach(venta::agregarDetalle);
        for (CrearVentaCommand.Pago pago : pagos) {
            Pago domain = new Pago();
            domain.setMetodoPagoId(pago.metodoPagoId());
            domain.setMetodoPagoNombre(metodos.get(pago.metodoPagoId()).getNombre());
            domain.setMonto(escala(pago.monto()));
            domain.setReferencia(limpiar(pago.referencia()));
            if (esEfectivo(metodos.get(pago.metodoPagoId()))) {
                domain.registrarPagoEfectivo(pago.montoRecibido());
            } else {
                domain.registrarPagoSinCambio(pago.referencia());
            }
            venta.agregarPago(domain);
        }
        return venta;
    }

    private Cliente resolverCliente(UUID clienteId) {
        if (clienteId == null) {
            return null;
        }
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
        if (!Boolean.TRUE.equals(cliente.getEstaActivo())) {
            throw new IllegalArgumentException("El cliente está inactivo: " + cliente.getNombre());
        }
        return cliente;
    }

    private void validarCommand(CrearVentaCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("La venta es obligatoria.");
        }
        if (command.items() == null || command.items().isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un producto.");
        }
        if (command.pagos() == null || command.pagos().isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un pago.");
        }
        for (CrearVentaCommand.Item item : command.items()) {
            if (item.productoId() == null) {
                throw new IllegalArgumentException("El producto es obligatorio.");
            }
            if (item.cantidad() < 1) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
            }
        }
        for (CrearVentaCommand.Pago pago : command.pagos()) {
            if (pago.metodoPagoId() == null) {
                throw new IllegalArgumentException("El método de pago es obligatorio.");
            }
            if (pago.monto() == null || pago.monto().signum() <= 0) {
                throw new IllegalArgumentException("El monto del pago debe ser mayor a cero.");
            }
            if (pago.montoRecibido() != null && pago.montoRecibido().signum() < 0) {
                throw new IllegalArgumentException("El monto recibido no puede ser negativo.");
            }
        }
    }

    private boolean esEfectivo(MetodoPago metodo) {
        return "Efectivo".equalsIgnoreCase(metodo.getNombre());
    }

    private BigDecimal porcentaje(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private BigDecimal escala(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("El monto es obligatorio.");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
