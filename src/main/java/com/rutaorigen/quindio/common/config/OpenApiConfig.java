package com.rutaorigen.quindio.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rutaOrigenOpenAPI() {
        final String schemeName = "BearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Ruta de Origen Quindío - API REST (M01 y M02)")
                        .version("3.0.0")
                        .description("API REST de los módulos M01 (Gestión de Inicio) y M02 (Gestión de Turistas) "
                                + "del proyecto formativo Ruta de Origen Quindío, con controladores independientes por funcionalidad.")
                        .contact(new Contact().name("Equipo Ruta de Origen Quindío - Ficha 3409871")))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pega el token obtenido en POST /api/v1/inicio/sesion/login")));
    }
}
