package com.example.homework8.forittests;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.Map;

public class RunPostgresContainerExtension implements BeforeAllCallback {

    private static final PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer<>("postgres:16-alpine")
            .withUsername("dbuser")
            .withPassword("dbpass")
            .withDatabaseName("test")
            .withExposedPorts(5432);

    @DynamicPropertySource
    @Override
    public void beforeAll(ExtensionContext context) {
        postgreSQLContainer.start();
        final var properties = System.getProperties();
        properties.putAll(
                Map.of(
                        "spring.datasource.url", postgreSQLContainer.getJdbcUrl(),
                        "spring.datasource.username", postgreSQLContainer.getUsername(),
                        "spring.datasource.password", postgreSQLContainer.getPassword()
                )
        );

        System.setProperties(properties);
    }
}
