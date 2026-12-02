package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.port.IPagoRepositoryPort;
import com.pos.api.infrastructure.persistence.irepository.IPagoJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/**
 * Adaptador de persistencia de consultas agregadas sobre pagos.
 */
@Component
public class PagoRepositoryAdapter implements IPagoRepositoryPort {

    private final IPagoJpaRepository repository;

    public PagoRepositoryAdapter(IPagoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumarEfectivoPorTurno(UUID turnoCajaId) {
        BigDecimal total = repository.sumarEfectivoPorTurno(turnoCajaId);
        return total == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : total.setScale(2, RoundingMode.HALF_UP);
    }
}
