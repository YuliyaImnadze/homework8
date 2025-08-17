package com.example.homework8.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record RestoreRequest(
        @Schema(description = "Идентификатор операции, требующей отката",
                example = "b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71", requiredMode = REQUIRED)
        @NotNull
        UUID operationId,

        @Schema(description = "Идентификатор операции восстановления",
                example = "d4fed9ad-1833-49c2-8d26-ade4c9e61fb0", requiredMode = REQUIRED)
        @NotNull
        UUID restoreOperationId) {
}
