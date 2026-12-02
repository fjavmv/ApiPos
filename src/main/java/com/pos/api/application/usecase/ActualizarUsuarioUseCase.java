package com.pos.api.application.usecase;

import com.pos.api.domain.exception.RolNoEncontradoException;
import com.pos.api.domain.exception.UsuarioDuplicadoException;
import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPasswordHasherPort;
import com.pos.api.domain.port.IRolRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

/**
 * Caso de uso: actualizar un usuario.
 * La contraseña es opcional; si se envía, se vuelve a hashear.
 */
@Service
public class ActualizarUsuarioUseCase {
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final IUsuarioRepositoryPort usuarioRepository;
    private final IRolRepositoryPort rolRepository;
    private final IPasswordHasherPort passwordHasher;

    public ActualizarUsuarioUseCase(IUsuarioRepositoryPort usuarioRepository,
                                    IRolRepositoryPort rolRepository,
                                    IPasswordHasherPort passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordHasher = passwordHasher;
    }

    public Usuario actualizar(UUID usuarioId, Usuario cambios, String passwordPlano) {
        Usuario existente = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        if (cambios.getNombre() == null || cambios.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del usuario es obligatorio.");
        }
        String email = normalizarEmail(cambios.getEmail());
        if (usuarioRepository.existsByEmailAndUsuarioIdNot(email, usuarioId)) {
            throw new UsuarioDuplicadoException(email);
        }
        Rol rol = resolverRol(cambios);

        existente.setNombre(cambios.getNombre().trim());
        existente.setEmail(email);
        existente.setRol(rol);
        if (passwordPlano != null && !passwordPlano.isBlank()) {
            if (passwordPlano.length() < LONGITUD_MINIMA_PASSWORD) {
                throw new IllegalArgumentException(
                        "La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres.");
            }
            existente.setPasswordHash(passwordHasher.hash(passwordPlano));
        }
        if (cambios.getEstaActivo() != null) {
            existente.setEstaActivo(cambios.getEstaActivo());
        }
        return usuarioRepository.save(existente);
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
