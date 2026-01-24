package com.example.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Desafio Bip")
                        .version("1.0")
                        .description("Sistema de controle de benefícios com CRUD e transferência entre dois benefícios.")
                        .contact(new Contact()
                                .name("Guilherme do Vale Castro Oliveira")
                                .email("guilhermevcoskype@gmail.com")));
    }
}