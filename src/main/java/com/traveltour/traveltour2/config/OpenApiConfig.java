package com.traveltour.traveltour2.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Travel Tour API",
                version = "1.0",
                description = "Website Travel Tour Api Docs",
                contact = @Contact(
                        name = "Do Quanh Dz",
                        email = "doquocanh121@gmail.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Server"),
//                @Server(url = "https://api.traveltour.com", description = "Production Server")
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class OpenApiConfig {
}
