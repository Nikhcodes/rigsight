package com.rigsight.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI rigSightOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development")
                ))
                // Register the JWT bearer scheme once
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, jwtSecurityScheme()))
                // Apply it globally – every endpoint requires auth unless overridden
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }

    private Info apiInfo() {
        return new Info()
                .title("RigSight – Oil & Gas Operations Monitoring API")
                .version("1.0.0")
                .description("""
                        Backend simulation platform for industrial monitoring in oil & gas environments.
                        
                        **How to authenticate:**
                        1. Call `POST /api/auth/login` with `admin` / `admin123!`
                        2. Copy the `token` from the response
                        3. Click the **Authorize 🔒** button above and enter: `Bearer <your-token>`
                        4. All subsequent requests will include the token automatically
                        
                        **Roles:**
                        - `OPERATOR` – read equipment, readings, alerts
                        - `ENGINEER` – OPERATOR + resolve alerts
                        - `ADMIN` – full access including equipment management and system summary
                        """)
                .contact(new Contact()
                        .name("RigSight")
                        .email("dev@rigsight.io"))
                .license(new License().name("MIT"));
    }

    private SecurityScheme jwtSecurityScheme() {
        return new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Paste your JWT token here (without the 'Bearer ' prefix)");
    }
}
