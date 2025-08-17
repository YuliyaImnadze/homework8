package com.example.homework8.service;

import com.example.homework8.dto.request.DebitRequest;
import com.example.homework8.dto.request.RestoreRequest;
import com.example.homework8.dto.response.LimitResponse;
import com.example.homework8.entity.LimitOperation;
import com.example.homework8.entity.OperationType;
import com.example.homework8.exception.OperationException;
import com.example.homework8.forittests.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LimitServiceTest extends AbstractIntegrationTest {

    @Autowired
    private LimitService limitService;

    @Test
    void getExistingLimitAccount() {
        createAndSafeLimitAccount();

        LimitResponse result = limitService.getOrCreate(1L);

        assertNotNull(result);
    }

    @Test
    void createNotExistingLimitAccount() {
        LimitResponse result = limitService.getOrCreate(146L);

        assertNotNull(result);
    }

    @Test
    void debitSuccses() {
        createAndSafeLimitAccount();
        UUID operationId = UUID.fromString("b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71");

        LimitResponse result = limitService.debit(1L,
                new DebitRequest(BigDecimal.valueOf(3000.00), operationId));

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(4000).setScale(2), result.remainingLimit());
        LimitOperation operation = operationRepository.findByOperationId(operationId).get();
        assertEquals(OperationType.DEBIT, operation.getType());
    }

    @Test
    void debitSameOperationAlreadyExists() {
        createAndSafeLimitAccount();
        UUID operationId = UUID.fromString("b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71");
        LimitOperation operation = new LimitOperation(operationId, 1L, BigDecimal.valueOf(3000.00),
                OperationType.DEBIT, UUID.randomUUID(), OffsetDateTime.now());
        operationRepository.save(operation);

        OperationException exception =  assertThrows(OperationException.class,
                () -> limitService.debit(1L, new DebitRequest(BigDecimal.valueOf(3000.00), operationId)));

        assertEquals("Operation with such an operationId=b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71 already exists",
                exception.getMessage());
    }

    @Test
    void restoreSuccess() {
        createAndSafeLimitAccount();
        UUID operationId = UUID.fromString("b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71");
        UUID restoreOperationId = UUID.fromString("7b2ab97e-5a0e-4097-a555-7302da877fe4");
        LimitOperation operation = new LimitOperation(operationId, 1L, BigDecimal.valueOf(4000.00),
                OperationType.DEBIT, UUID.randomUUID(), OffsetDateTime.now());
        operationRepository.save(operation);

        LimitResponse result = limitService.restore(1L, new RestoreRequest(operationId, restoreOperationId));
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(10000).setScale(2), result.remainingLimit());
        List<LimitOperation> all = operationRepository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void restoreOperationDoesNotApplyToClient() {
        createAndSafeLimitAccount();
        UUID operationId = UUID.fromString("b0c0f8c2-b8f9-4e2c-a0f0-6b7a0a8d9f71");
        UUID restoreOperationId = UUID.fromString("7b2ab97e-5a0e-4097-a555-7302da877fe4");
        LimitOperation operation = new LimitOperation(operationId, 1L, BigDecimal.valueOf(3000.00),
                OperationType.DEBIT, UUID.randomUUID(), OffsetDateTime.now());
        operationRepository.save(operation);

        OperationException exception =  assertThrows(OperationException.class,
                () -> limitService.restore(3L, new RestoreRequest(operationId, restoreOperationId)));

        assertEquals("This operation does not apply to the client with the id=3", exception.getMessage());
    }

    @Test
    void increasingDailyLimit() {
        createAndSafeLimitAccount();

        LimitResponse result = limitService.setDailyLimit(1L, BigDecimal.valueOf(20000.00));

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(13000).setScale(2), result.remainingLimit());
        assertEquals(BigDecimal.valueOf(20000).setScale(2), result.dailyLimit());
    }

    @Test
    void reducingDailyLimit() {
        createAndSafeLimitAccount();

        LimitResponse result = limitService.setDailyLimit(1L, BigDecimal.valueOf(5000.00));

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(5000).setScale(2), result.remainingLimit());
        assertEquals(BigDecimal.valueOf(5000.00).setScale(2), result.dailyLimit());
    }
}