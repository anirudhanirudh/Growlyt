package com.growlyt.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger documentation configuration.
 * Provides comprehensive API documentation with JWT authentication.
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Growlyt}")
    private String applicationName;

    @Value("${growlyt.api.version:1.0.0}")
    private String apiVersion;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Growlyt API")
                        .description("""
                                # Growlyt - AI-Powered Digital Marketing Platform API

                                This API powers the Growlyt platform, an autonomous AI marketing engine that transforms
                                business ideas into lead-generating machines.

                                ## Features
                                - Dual website architecture (Company + Blog sites)
                                - AI-powered content generation
                                - SEO automation and optimization
                                - Lead capture and nurturing
                                - Comprehensive analytics and reporting

                                ## Authentication
                                Most endpoints require JWT authentication. Obtain a token via `/api/v1/auth/login`
                                and include it in the `Authorization` header as `Bearer <token>`.

                                ## Rate Limiting
                                API requests are rate-limited based on subscription tier:
                                - Starter: 100 requests/minute
                                - Growth: 500 requests/minute
                                - Scale: 2000 requests/minute
                                - Enterprise: 10000 requests/minute

                                Rate limit headers are included in all responses.
                                """)
                        .version(apiVersion)
                        .contact(new Contact()
                                .name("Growlyt Support")
                                .email("support@growlyt.com")
                                .url("https://growlyt.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://growlyt.com/terms")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Development"),
                        new Server().url("https://api.growlyt.com").description("Production")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token obtained from /api/v1/auth/login")));
    }
}
