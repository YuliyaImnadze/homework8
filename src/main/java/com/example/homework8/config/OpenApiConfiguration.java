package com.example.homework8.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openApi(@Value("${app.version:undefined}") final String appVersion) {
        return new OpenAPI().info(apiInfo(appVersion)).addServersItem(new Server().url("/"));
    }

    private Info apiInfo(final String appVersion) {
        return new Info()
                .title("limits")
                .description("Сервис лимитов")
                .version(appVersion);
    }
}
