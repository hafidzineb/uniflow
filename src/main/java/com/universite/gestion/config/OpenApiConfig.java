package com.universite.gestion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Informations affichées en haut de la documentation Swagger (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI uniflowOpenApi() {
        return new OpenAPI().info(new Info()
                .title("UniFlow API")
                .version("1.0.0")
                .description("Gestion des étudiants, des formations et des inscriptions."));
    }
}
