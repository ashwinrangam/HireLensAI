package com.hirelens.app.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hireLensOpenApi() {
        final String bearerScheme = "bearerAuth";
        return new OpenAPI()
                .info(
                        new Info()
                                .title("HireLens Backend API")
                                .description(
                                        "HireLens AI platform backend services including auth, candidate and employer profiles, resumes, jobs, and search")
                                .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(bearerScheme))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        bearerScheme,
                                        new SecurityScheme()
                                                .name(bearerScheme)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                                .description(
                                                        "JWT access token from /api/auth/login")));
    }
}
