package com.pos.api.application.usecase;

import com.pos.api.domain.exception.AccesoDenegadoException;
import com.pos.api.domain.exception.TurnoCajaNoEncontradoException;
import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPagoRepositoryPort;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

/**
 * Caso de uso: cerrar un turno de caja.
 * Solo el usuario que lo abrió o un administrador pueden cerrarlo.
 */
@Service
public class CerrarTurnoCajaUseCase {
    private static final Logger log = LoggerFactory.getLogger(CerrarTurnoCajaUseCase.class);

    private final ITurnoCajaRepositoryPort turnoRepository;
    private final IUsuarioRepositoryPort usuarioRepository;
    private final IPagoRepositoryPort pagoRepository;

    public CerrarTurnoCajaUseCase(ITurnoCajaRepositoryPort turnoRepository,
                                  IUsuarioRepositoryPort usuarioRepository,
                                  IPagoRepositoryPort pagoRepository) {
        this.turnoRepository = turnoRepository;
        this.usuarioRepository = usuarioRepository;
        this.pagoRepository = pagoRepository;
    }

    public TurnoCaja cerrar(UUID turnoCajaId, String email, BigDecimal montoFinalReal) {
        TurnoCaja turno = turnoRepository.findById(turnoCajaId)
                .orElseThrow(() -> new TurnoCajaNoEncontradoException(turnoCajaId));
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new UsuarioNoEncontradoException(email));
        if (!turno.estaAbierto()) {
            throw new IllegalArgumentException("El turno de caja ya está cerrado.");
        }
        if (!usuario.getUsuarioId().equals(turno.getUsuarioAperturaId()) && !esAdministrador(usuario)) {
            throw new AccesoDenegadoException(
                    "Solo el usuario que abrió el turno o un administrador puede cerrarlo.");
        }
        BigDecimal efectivo = pagoRepository.sumarEfectivoPorTurno(turnoCajaId);
        BigDecimal montoFinalSistema = turno.getMontoInicial()
                .add(efectivo == null ? BigDecimal.ZERO : efectivo);
        turno.cerrar(montoFinalSistema, montoFinalReal, LocalDateTime.now());
        log.info("Cerrando turno de caja id='{}' por usuario='{}' efectivo={} montoSistema={} montoReal={} diferencia={}",
                turnoCajaId, email, efectivo, turno.getMontoFinalSistema(),
                turno.getMontoFinalReal(), turno.getDiferencia());
        return turnoRepository.save(turno);
    }

    private boolean esAdministrador(Usuario usuario) {
        return usuario.getRol() != null
                && "Administrador".equalsIgnoreCase(usuario.getRol().getNombre());
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
