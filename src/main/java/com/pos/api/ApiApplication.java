package com.pos.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API POS.
 *
 * <p>{@code @SpringBootApplication} activa la autoconfiguración de Spring Boot,
 * el escaneo de componentes del paquete {@code com.pos.api} y la configuración
 * central de la aplicación.</p>
 */
@SpringBootApplication
public class ApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiApplication.class, args);
	}

}
