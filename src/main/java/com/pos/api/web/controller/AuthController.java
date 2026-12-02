package com.pos.api.web.controller;

import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import com.pos.api.infrastructure.security.JwtService;
import com.pos.api.web.dto.LoginRequest;
import com.pos.api.web.dto.LoginResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Autenticación por JWT. Es el único endpoint público de la API, junto con Scalar y el health check.
 */
@RestController
@RequestMapping("/api/auth")
@SecurityRequirements
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final IUsuarioRepositoryPort usuarioRepository;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          IUsuarioRepositoryPort usuarioRepository,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    /**
     * Valida email y contraseña y devuelve un token Bearer.
     *
     * @return 200 con el token; 401 si las credenciales son inválidas o el usuario está inactivo
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
            log.info("Login exitoso email='{}'", authentication.getName());
        } catch (AuthenticationException ex) {
            log.warn("Login rechazado email='{}': {}", email, ex.getMessage());
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", HttpStatus.UNAUTHORIZED.value());
            body.put("errors", "Credenciales inválidas.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNoEncontradoException(email));
        LoginResponse respuesta = new LoginResponse(
                jwtService.generar(usuario),
                "Bearer",
                jwtService.getExpirationSeconds(),
                usuario.getUsuarioId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol() == null ? null : usuario.getRol().getNombre()
        );
        return ResponseEntity.ok(respuesta);
    }
}
