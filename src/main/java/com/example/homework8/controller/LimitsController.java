package com.example.homework8.controller;

import com.example.homework8.dto.request.DebitRequest;
import com.example.homework8.dto.request.RestoreRequest;
import com.example.homework8.dto.response.LimitResponse;
import com.example.homework8.service.LimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RequiredArgsConstructor
@RestController
@RequestMapping(LimitRestApi.BASE_PATH)
public class LimitsController implements LimitRestApi {

    private final LimitService service;

    @Override
    public LimitResponse get(@PathVariable Long clientId) {
        return service.getOrCreate(clientId);
    }

    @Override
    public LimitResponse debit(@PathVariable Long clientId, @Valid @RequestBody DebitRequest request) {
        return service.debit(clientId, request);
    }

    @Override
    public LimitResponse restore(@PathVariable Long clientId, @Valid @RequestBody RestoreRequest request) {
        return service.restore(clientId, request);
    }

    @Override
    public LimitResponse setDailyLimit(@PathVariable Long clientId, @RequestParam BigDecimal newTotal) {
        return service.setDailyLimit(clientId, newTotal);
    }
}
