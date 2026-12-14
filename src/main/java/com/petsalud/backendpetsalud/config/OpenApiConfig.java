package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI petsaludOpenAPI() {
        final String descripcion = "API REST del sistema backend de la clínica veterinaria PetSalud. "
                + "El proyecto sigue una arquitectura modular por dominios funcionales "
                + "(Usuarios, Mascotas, Citas, Expedientes Médicos, Productos, Ventas, Recompensas y Notificaciones) "
                + "bajo el prefijo /api, preparada para evolucionar a microservicios independientes. "
                + "Las respuestas usan Hypermedia as the Engine of Application State (HATEOAS) en formato HAL "
                + "(application/hal+json) con enlaces _links y colecciones _embedded. "
                + "La seguridad se basa en HTTP Basic para todos los endpoints, excepto el registro público.";

        return new OpenAPI()
                .info(new Info()
                        .title("PetSalud API")
                        .version("1.0.0")
                        .description(descripcion))
                .servers(List.of(new Server().url("/").description("Servidor actual (URL relativa)")))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Autenticación HTTP Basic con email y contraseña")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
