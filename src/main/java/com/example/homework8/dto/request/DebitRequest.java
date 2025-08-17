package com.example.homework8.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record DebitRequest(
        @Schema(description = "Сумма операции", example = "1000.00", requiredMode = REQUIRED)
        @NotNull
        BigDecimal amount,

        @Schema(description = "Идентификатор операции", example = "b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71",
        requiredMode = REQUIRED)
        @NotNull
        UUID operationId) {}
