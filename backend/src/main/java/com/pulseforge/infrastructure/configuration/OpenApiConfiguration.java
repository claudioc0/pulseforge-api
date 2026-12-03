package com.pulseforge.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI pulseForgeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PulseForge API")
                        .version("v1")
                        .description("API de gestão de treinos e sobrecarga progressiva construída em Clean Architecture (Spring Boot 3 + ArchUnit).")
                        .contact(new Contact().name("Claudio").url("https://github.com/claudioc0/pulseforge-api")));
    }
}
