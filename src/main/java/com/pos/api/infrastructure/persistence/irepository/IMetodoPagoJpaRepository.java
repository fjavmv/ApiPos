package com.pos.api.infrastructure.persistence.irepository;

import com.pos.api.infrastructure.persistence.entity.MetodoPagoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio Spring Data JPA de métodos de pago.
 */
@Repository
public interface IMetodoPagoJpaRepository extends JpaRepository<MetodoPagoEntity, UUID> {

    List<MetodoPagoEntity> findByEstaActivoTrueOrderByNombreAsc();
}
