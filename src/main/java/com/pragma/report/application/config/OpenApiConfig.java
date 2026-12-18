package com.pragma.report.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reportOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("— Report Microservice API")
                        .description("Reactive MongoDB microservice for bootcamp analytics and metrics (HU 8, HU 9).")
                        .version("1.0.0"));
    }
}
