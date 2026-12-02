package com.pos.api.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadatos de OpenAPI y requisito global de autenticación Bearer.
 * El esquema {@code bearerAuth} se declara en {@code SecurityConfig}.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI posOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API POS")
                        .version("1.0.2")
                        .description("""
                                API REST del punto de venta: catálogo, inventario, clientes,
                                caja y turnos, ventas con pagos mixtos, anulación auditada
                                y reportes. Autenticación JWT stateless con roles
                                Administrador y Cajero.
                                """))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
