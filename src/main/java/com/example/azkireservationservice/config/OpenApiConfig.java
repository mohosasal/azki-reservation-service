package com.example.azkireservationservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Azki Reservation Service",
        version = "1.0.0",
        description = "Reservation API for finding and claiming the nearest available slot."
    ),
    servers = @Server(
        url = "http://localhost:8080",
        description = "Local environment"
    )
)
public class OpenApiConfig {
}
