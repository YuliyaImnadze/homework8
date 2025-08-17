package com.example.homework8.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record LimitResponse(
        @Schema(description = "Идентификатор клиента", example = "1",
                requiredMode = REQUIRED)
        Long clientId,

        @Schema(description = "Размер суточного лимита", example = "10000.00",
                requiredMode = REQUIRED)
        BigDecimal dailyLimit,

        @Schema(description = "Остаток суточного лимита", example = "7000.00",
                requiredMode = REQUIRED)
        BigDecimal remainingLimit,

        @Schema(description = "Дата изменения суточного лимита", example = "2025-08-16T21:00:00Z",
                requiredMode = REQUIRED)
        OffsetDateTime lastResetLimitDate
) {
    public LimitResponse {
        if (dailyLimit != null) {
            dailyLimit = dailyLimit.setScale(2);
        }
        if (remainingLimit != null) {
            remainingLimit = remainingLimit.setScale(2);
        }
    }
}

