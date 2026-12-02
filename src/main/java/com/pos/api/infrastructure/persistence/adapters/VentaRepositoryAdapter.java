package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.EstadoVenta;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Venta;
import com.pos.api.domain.exception.VentaNoEncontradaException;
import com.pos.api.domain.port.IVentaRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.VentaEntity;
import com.pos.api.infrastructure.persistence.irepository.IVentaJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.VentaMapper;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa el puerto de dominio de ventas.
 */
@Component
public class VentaRepositoryAdapter implements IVentaRepositoryPort {

    private final IVentaJpaRepository repository;
    private final VentaMapper ventaMapper;
    private final EntityManager entityManager;

    public VentaRepositoryAdapter(IVentaJpaRepository repository,
                                  VentaMapper ventaMapper,
                                  EntityManager entityManager) {
        this.repository = repository;
        this.ventaMapper = ventaMapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Venta> buscar(String filtro,
                                EstadoVenta estado,
                                UUID turnoCajaId,
                                UUID clienteId,
                                int pagina,
                                int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "fechaVenta"));
        Page<VentaEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                estado == null ? "" : estado.getValor(),
                turnoCajaId,
                clienteId,
                pageable);
        List<Venta> contenido = page.getContent().stream()
                .map(ventaMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    /**
     * Guarda la venta con su detalle y sus pagos en cascada y la relee completa
     * para devolver los ids generados.
     */
    @Override
    @Transactional
    public Venta save(Venta venta) {
        VentaEntity guardada = repository.saveAndFlush(ventaMapper.toEntity(venta));
        UUID ventaId = guardada.getVentaId();
        entityManager.clear();
        return repository.findById(ventaId)
                .map(ventaMapper::toDomainConDetalle)
                .orElseGet(() -> ventaMapper.toDomainConDetalle(guardada));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Venta> findById(UUID ventaId) {
        return repository.findById(ventaId).map(ventaMapper::toDomainConDetalle);
    }

    /** Busca una venta bloqueando su fila para evitar anulaciones concurrentes. */
    @Override
    @Transactional
    public Optional<Venta> findByIdParaActualizar(UUID ventaId) {
        return repository.findByIdParaActualizar(ventaId).map(ventaMapper::toDomainConDetalle);
    }

    /** Actualiza el estado a anulada y persiste la auditoría; devuelve la venta recargada. */
    @Override
    @Transactional
    public Venta registrarAnulacion(UUID ventaId,
                                    UUID usuarioAnulacionId,
                                    String motivo,
                                    LocalDateTime fechaAnulacion) {
        VentaEntity entity = repository.findById(ventaId)
                .orElseThrow(() -> new VentaNoEncontradaException(ventaId));
        ventaMapper.aplicarAnulacion(entity, usuarioAnulacionId, motivo, fechaAnulacion);
        repository.saveAndFlush(entity);
        entityManager.clear();
        return repository.findById(ventaId)
                .map(ventaMapper::toDomainConDetalle)
                .orElseThrow(() -> new VentaNoEncontradaException(ventaId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Venta> findByNumeroTicket(String numeroTicket) {
        return repository.findByNumeroTicket(numeroTicket).map(ventaMapper::toDomainConDetalle);
    }

    @Override
    @Transactional
    public long siguienteNumeroTicket() {
        Long siguiente = repository.siguienteNumeroTicket();
        return siguiente == null ? 0L : siguiente;
    }
}
