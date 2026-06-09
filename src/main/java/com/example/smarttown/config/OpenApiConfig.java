package com.example.smarttown.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Маркування класу як джерела конфігураційних бінів для контексту Spring Boot
// Annotating class as a configuration source to manage lifecycle bean definitions
@Configuration
public class OpenApiConfig {

    // Створення та налаштування глобального об'єкта OpenAPI метаданих для Swagger UI
    // Instantiating and customizing global OpenAPI metadata bean properties for Swagger UI presentation layer
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        // Кастомізація заголовка, версії та опису на головній сторінці документації
                        // Customizing display title, artifact version and metadata description on the API docs homepage
                        .title("SmartTown API Портал")
                        .version("1.0.0")
                        .description("REST API для інтеграції міських служб, автоматичного парсингу новин, " +
                                "моніторингу погоди (Meteofor) та екологічного стану міста Дніпро."));
    }
}