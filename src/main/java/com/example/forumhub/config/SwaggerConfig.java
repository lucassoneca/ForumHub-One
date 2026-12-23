package com.example.forumhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação interativa em /api/docs. */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI()
                .info(new Info().title("ForumHub").version("1.0").description("API de um fórum de dúvidas, com login JWT."))
                // Habilita o botão "Authorize" para colar o token
                .components(new Components().addSecuritySchemes("token",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("token"));
    }
}
