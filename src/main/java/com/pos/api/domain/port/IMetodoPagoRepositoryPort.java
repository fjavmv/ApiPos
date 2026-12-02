package com.pos.api.domain.port;

import com.pos.api.domain.model.MetodoPago;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida del dominio para el catálogo de métodos de pago.
 */
public interface IMetodoPagoRepositoryPort {

    /** Busca un método de pago por su identificador. */
    Optional<MetodoPago> findById(UUID metodoPagoId);

    /** Lista los métodos de pago activos ordenados por nombre. */
    List<MetodoPago> listarActivos();
}
