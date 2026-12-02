package com.pos.api.domain.port;

/**
 * Puerto de salida para el hashing de contraseñas.
 * Mantiene al dominio independiente del algoritmo concreto (BCrypt en infraestructura).
 */
public interface IPasswordHasherPort {

    /** Genera el hash de una contraseña en texto plano. */
    String hash(String passwordPlano);

    /** Indica si la contraseña en texto plano coincide con el hash almacenado. */
    boolean matches(String passwordPlano, String passwordHash);
}
