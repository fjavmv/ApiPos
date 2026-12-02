package com.pos.api.web.mapper;

import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.web.dto.TurnoCajaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper de salida de turnos de caja.
 */
@Component
public class TurnoCajaResponseMapper {

    public TurnoCajaResponse toResponse(TurnoCaja domain) {
        if (domain == null) {
            return null;
        }
        return new TurnoCajaResponse(
                domain.getTurnoCajaId(),
                domain.getUsuarioAperturaId(),
                domain.getUsuarioAperturaNombre(),
                domain.getFechaApertura(),
                domain.getMontoInicial(),
                domain.getFechaCierre(),
                domain.getMontoFinalSistema(),
                domain.getMontoFinalReal(),
                domain.getDiferencia(),
                domain.getEstado() == null ? null : domain.getEstado().getValor(),
                domain.getFechaAlta(),
                domain.getUltimaActualizacion()
        );
    }
}
