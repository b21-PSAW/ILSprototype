package edu.demo.edubackend.config;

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
                        .title("Intelligent Learning System API")
                        .description("Backend REST API documentation for ILS project")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Your Team Name")
                                .email("team@example.com")));
    }
}
