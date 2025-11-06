package com.vinogradovbackend.t2testtask.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Awards Service API")
                        .version("1.0.0")
                        .description("REST API for managing employee awards via file upload")
                        .contact(new Contact()
                                .name("Development Team")
                                .email("dev@company.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Development Server"),
                        new Server().url("https://api.company.com").description("Production Server")
                ));
    }
}
