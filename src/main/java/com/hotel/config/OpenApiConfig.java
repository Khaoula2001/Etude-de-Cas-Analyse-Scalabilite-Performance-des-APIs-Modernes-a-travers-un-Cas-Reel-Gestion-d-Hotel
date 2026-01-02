package com.hotel.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hotelOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Hotel Management API")
                        .description("API Documentation for Hotel Management System Study (REST, SOAP, GraphQL, gRPC)")
                        .version("1.0.0"));
    }
}
