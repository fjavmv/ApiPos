package com.pos.api.infrastructure.security;

import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Carga los usuarios para que {@code DaoAuthenticationProvider} valide el login.
 * Un usuario inactivo o con rol inactivo queda deshabilitado.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final IUsuarioRepositoryPort usuarioRepository;

    public UsuarioDetailsService(IUsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String emailNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));
        if (usuario.getRol() == null) {
            throw new UsernameNotFoundException("El usuario no tiene un rol asignado.");
        }
        boolean habilitado = Boolean.TRUE.equals(usuario.getEstaActivo())
                && Boolean.TRUE.equals(usuario.getRol().getEstaActivo());
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPasswordHash())
                .authorities("ROLE_" + usuario.getRol().getNombre())
                .disabled(!habilitado)
                .build();
    }
}
