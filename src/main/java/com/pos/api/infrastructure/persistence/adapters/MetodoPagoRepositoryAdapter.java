package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.model.MetodoPago;
import com.pos.api.domain.port.IMetodoPagoRepositoryPort;
import com.pos.api.infrastructure.persistence.irepository.IMetodoPagoJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.MetodoPagoMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa el puerto de métodos de pago.
 */
@Component
public class MetodoPagoRepositoryAdapter implements IMetodoPagoRepositoryPort {

    private final IMetodoPagoJpaRepository repository;
    private final MetodoPagoMapper metodoPagoMapper;

    public MetodoPagoRepositoryAdapter(IMetodoPagoJpaRepository repository,
                                       MetodoPagoMapper metodoPagoMapper) {
        this.repository = repository;
        this.metodoPagoMapper = metodoPagoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MetodoPago> findById(UUID metodoPagoId) {
        return repository.findById(metodoPagoId).map(metodoPagoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPago> listarActivos() {
        return repository.findByEstaActivoTrueOrderByNombreAsc().stream()
                .map(metodoPagoMapper::toDomain)
                .toList();
    }
}
