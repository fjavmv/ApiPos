package com.pos.api.infrastructure.persistence.mappers;

import com.pos.api.domain.model.EstadoTurnoCaja;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.infrastructure.persistence.entity.TurnoCajaEntity;
import com.pos.api.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Mapper de persistencia de turnos de caja.
 */
@Component
public class TurnoCajaMapper {

    /** Convierte la entidad en modelo de dominio; devuelve {@code null} si la entidad es nula. */
    public TurnoCaja toDomain(TurnoCajaEntity entity) {
        if (entity == null) {
            return null;
        }
        TurnoCaja domain = new TurnoCaja();
        domain.setTurnoCajaId(entity.getTurnoCajaId());
        if (entity.getUsuarioApertura() != null) {
            domain.setUsuarioAperturaId(entity.getUsuarioApertura().getUsuarioId());
            domain.setUsuarioAperturaNombre(entity.getUsuarioApertura().getNombre());
        }
        domain.setFechaApertura(entity.getFechaApertura());
        domain.setMontoInicial(entity.getMontoInicial());
        domain.setFechaCierre(entity.getFechaCierre());
        domain.setMontoFinalSistema(entity.getMontoFinalSistema());
        domain.setMontoFinalReal(entity.getMontoFinalReal());
        domain.setDiferencia(entity.getDiferencia());
        domain.setEstado(EstadoTurnoCaja.from(entity.getEstado()));
        domain.setFechaAlta(entity.getFechaAlta());
        domain.setUltimaActualizacion(entity.getUltimaActualizacion());
        return domain;
    }

    /** Convierte el dominio en entidad JPA; la relación con el usuario solo lleva el id. */
    public TurnoCajaEntity toEntity(TurnoCaja domain) {
        if (domain == null) {
            return null;
        }
        TurnoCajaEntity entity = new TurnoCajaEntity();
        entity.setTurnoCajaId(domain.getTurnoCajaId());
        entity.setUsuarioApertura(referenciaUsuario(domain.getUsuarioAperturaId()));
        entity.setFechaApertura(domain.getFechaApertura());
        entity.setMontoInicial(domain.getMontoInicial());
        entity.setFechaCierre(domain.getFechaCierre());
        entity.setMontoFinalSistema(domain.getMontoFinalSistema());
        entity.setMontoFinalReal(domain.getMontoFinalReal());
        entity.setDiferencia(domain.getDiferencia());
        entity.setEstado(domain.getEstado() == null ? null : domain.getEstado().getValor());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setUltimaActualizacion(domain.getUltimaActualizacion());
        return entity;
    }

    private UsuarioEntity referenciaUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setUsuarioId(usuarioId);
        return usuario;
    }
}
