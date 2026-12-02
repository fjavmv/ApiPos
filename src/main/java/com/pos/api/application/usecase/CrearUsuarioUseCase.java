package com.pos.api.application.usecase;

import com.pos.api.domain.exception.RolNoEncontradoException;
import com.pos.api.domain.exception.UsuarioDuplicadoException;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPasswordHasherPort;
import com.pos.api.domain.port.IRolRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Caso de uso: registrar un usuario con contraseña hasheada.
 */
@Service
public class CrearUsuarioUseCase {
    private static final Logger log = LoggerFactory.getLogger(CrearUsuarioUseCase.class);
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final IUsuarioRepositoryPort usuarioRepository;
    private final IRolRepositoryPort rolRepository;
    private final IPasswordHasherPort passwordHasher;

    public CrearUsuarioUseCase(IUsuarioRepositoryPort usuarioRepository,
                               IRolRepositoryPort rolRepository,
                               IPasswordHasherPort passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordHasher = passwordHasher;
    }

    public Usuario execute(Usuario usuario, String passwordPlano) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del usuario es obligatorio.");
        }
        if (passwordPlano == null || passwordPlano.length() < LONGITUD_MINIMA_PASSWORD) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres.");
        }
        String email = normalizarEmail(usuario.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new UsuarioDuplicadoException(email);
        }
        Rol rol = resolverRol(usuario);
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setEmail(email);
        usuario.setRol(rol);
        usuario.setPasswordHash(passwordHasher.hash(passwordPlano));
        usuario.setEstaActivo(true);
        log.info("Creando usuario email='{}' rol='{}'", email, rol.getNombre());
        return usuarioRepository.save(usuario);
    }

    private Rol resolverRol(Usuario usuario) {
        if (usuario.getRol() == null || usuario.getRol().getRolId() == null) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }
        Rol rol = rolRepository.findById(usuario.getRol().getRolId())
                .orElseThrow(() -> new RolNoEncontradoException(usuario.getRol().getRolId()));
        if (!Boolean.TRUE.equals(rol.getEstaActivo())) {
            throw new IllegalArgumentException("El rol seleccionado no está activo.");
        }
        return rol;
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email es obligatorio.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
