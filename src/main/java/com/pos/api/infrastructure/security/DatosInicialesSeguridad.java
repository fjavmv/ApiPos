package com.pos.api.infrastructure.security;

import com.pos.api.domain.model.Rol;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IPasswordHasherPort;
import com.pos.api.domain.port.IRolRepositoryPort;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Crea los roles base y un usuario administrador si aún no existen.
 * Las credenciales se configuran con variables de entorno en producción.
 */
@Component
public class DatosInicialesSeguridad implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DatosInicialesSeguridad.class);

    private final IRolRepositoryPort rolRepository;
    private final IUsuarioRepositoryPort usuarioRepository;
    private final IPasswordHasherPort passwordHasher;

    @Value("${security.admin.nombre:Administrador}")
    private String adminNombre;
    @Value("${security.admin.email:admin@pos.local}")
    private String adminEmail;
    @Value("${security.admin.password:admin123}")
    private String adminPassword;

    public DatosInicialesSeguridad(IRolRepositoryPort rolRepository,
                                   IUsuarioRepositoryPort usuarioRepository,
                                   IPasswordHasherPort passwordHasher) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Rol administrador = asegurarRol("Administrador");
        asegurarRol("Cajero");

        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(adminNombre);
        usuario.setEmail(email);
        usuario.setRol(administrador);
        usuario.setPasswordHash(passwordHasher.hash(adminPassword));
        usuario.setEstaActivo(true);
        usuarioRepository.save(usuario);
        log.info("Usuario administrador inicial creado con email='{}'", email);
    }

    private Rol asegurarRol(String nombre) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rol.setEstaActivo(true);
            log.info("Rol base creado: '{}'", nombre);
            return rolRepository.save(rol);
        });
    }
}
