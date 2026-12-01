package com.almacen.service_ventas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().servers(java.util.List.of(new io.swagger.v3.oas.models.servers.Server().url("http://localhost:9090").description("API Gateway")))
                .info(new Info()
                        .title("API Almacén Cecilia - Servicio de Ventas")
                        .version("1.0")
                        .description("Microservicio para la gestión de ventas y transacciones"))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("Bearer Authentication"))
                .components(new io.swagger.v3.oas.models.Components().addSecuritySchemes("Bearer Authentication", 
                        new io.swagger.v3.oas.models.security.SecurityScheme()
                            .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                            .bearerFormat("JWT")
                            .scheme("bearer")));
    }
}