package com.example.homework8.controller;

import com.example.homework8.dto.request.DebitRequest;
import com.example.homework8.dto.request.RestoreRequest;
import com.example.homework8.dto.response.LimitResponse;
import com.example.homework8.exception.BaseExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Validated
public interface LimitRestApi {

    String BASE_PATH = "/api/v1/limits";

    @GetMapping("/{clientId}")
    @Operation(summary = "Получить данные о лимите клиента или создать, если записи нет")
    @ApiResponse(responseCode = "200", description = "Успешный ответ", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервиса",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    LimitResponse get(@PathVariable Long clientId);


    @PostMapping("/{clientId}/debit")
    @Operation(summary = "Списать сумму остатка дневного лимита на сумму операции")
    @ApiResponse(responseCode = "200", description = "Успешный ответ", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Предоставлены некорректные данные",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервиса",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    LimitResponse debit(@PathVariable Long clientId, @Valid @RequestBody DebitRequest request);


    @PostMapping("/{clientId}/restore")
    @Operation(summary = "Восстановить сумму остатка дневного лимита на сумму операции")
    @ApiResponse(responseCode = "200", description = "Успешный ответ", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Предоставлены некорректные данные",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    @ApiResponse(responseCode = "404", description = "Операция для восстановления не найдена",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    @ApiResponse(responseCode = "409", description = "Данные для восстановления не совпадают",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервиса",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    LimitResponse restore(@PathVariable Long clientId, @Valid @RequestBody RestoreRequest request);


    @PostMapping("/{clientId}/set-daily-limit")
    @Operation(summary = "Получить данные о лимите клиента или создать, если записи нет")
    @ApiResponse(responseCode = "200", description = "Успешный ответ", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Предоставлены некорректные данные",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервиса",
            content = @Content(schema = @Schema(implementation = BaseExceptionResponse.class)))
    LimitResponse setDailyLimit(@PathVariable Long clientId, @RequestParam BigDecimal newTotal);
}
