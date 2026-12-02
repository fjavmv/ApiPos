package com.pos.api.application.usecase;

import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.TurnoCaja;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.ITurnoCajaRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Caso de uso: abrir un turno de caja para el usuario autenticado.
 * Solo puede existir un turno abierto a la vez.
 */
@Service
public class AbrirTurnoCajaUseCase {
    private static final Logger log = LoggerFactory.getLogger(AbrirTurnoCajaUseCase.class);

    private final ITurnoCajaRepositoryPort turnoRepository;
    private final IUsuarioRepositoryPort usuarioRepository;

    public AbrirTurnoCajaUseCase(ITurnoCajaRepositoryPort turnoRepository,
                                 IUsuarioRepositoryPort usuarioRepository) {
        this.turnoRepository = turnoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public TurnoCaja abrir(String email, BigDecimal montoInicial) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new UsuarioNoEncontradoException(email));
        TurnoCaja turno = TurnoCaja.abrir(usuario.getUsuarioId(), LocalDateTime.now(), montoInicial);
        if (turnoRepository.existsAbierto()) {
            throw new IllegalArgumentException("Ya existe un turno de caja abierto.");
        }
        log.info("Abriendo turno de caja usuario='{}' montoInicial={}", email, montoInicial);
        return turnoRepository.save(turno);
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
