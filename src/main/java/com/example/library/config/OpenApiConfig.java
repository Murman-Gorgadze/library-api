package com.example.library.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration. Registers HTTP Basic as a security scheme so that the
 * "Authorize" button in Swagger UI can be used to test the authenticated endpoints.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Library API", version = "1.0.0",
                description = "REST API for managing authors, books and categories"),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {
}
