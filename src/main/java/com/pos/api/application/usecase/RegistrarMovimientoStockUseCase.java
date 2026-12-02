package com.pos.api.application.usecase;

import com.pos.api.domain.exception.ProductoNoEncontradoException;
import com.pos.api.domain.model.MovimientoStock;
import com.pos.api.domain.model.Producto;
import com.pos.api.domain.port.IMovimientoStockRepositoryPort;
import com.pos.api.domain.port.IProductoDomainRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: registrar un movimiento de inventario y actualizar el stock del producto.
 *
 * <p>El método es transaccional y bloquea la fila del producto antes de leerla, de modo
 * que dos movimientos concurrentes no se pisen el stock. Si la validación falla, ni el
 * stock ni el Kardex se modifican.</p>
 */
@Service
public class RegistrarMovimientoStockUseCase {
    private static final Logger log = LoggerFactory.getLogger(RegistrarMovimientoStockUseCase.class);

    private final IProductoDomainRepositoryPort productoRepository;
    private final IMovimientoStockRepositoryPort movimientoRepository;

    public RegistrarMovimientoStockUseCase(IProductoDomainRepositoryPort productoRepository,
                                           IMovimientoStockRepositoryPort movimientoRepository) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    /**
     * Valida el movimiento, aplica su efecto sobre el stock y lo guarda en el Kardex.
     *
     * @param movimiento movimiento construido por el mapper web
     * @return movimiento persistido con el stock resultante del producto
     * @throws ProductoNoEncontradoException si el producto no existe
     * @throws IllegalArgumentException      si los datos del movimiento son inválidos o falta stock
     */
    @Transactional
    public MovimientoStock ejecutar(MovimientoStock movimiento) {
        movimiento.validar();
        movimiento.setMotivo(movimiento.getMotivo().trim());
        log.info("Registrando movimiento tipo={} productoId={} cantidad={}",
                movimiento.getTipo(), movimiento.getProductoId(), movimiento.getCantidad());

        Producto producto = productoRepository.findByProductoIdParaActualizar(movimiento.getProductoId())
                .orElseThrow(() -> new ProductoNoEncontradoException(
                        "No existe el producto con el id: " + movimiento.getProductoId()));

        movimiento.aplicarA(producto);
        productoRepository.save(producto);
        MovimientoStock guardado = movimientoRepository.save(movimiento);
        guardado.setStockActualResultante(producto.getStockActual());
        return guardado;
    }
}
