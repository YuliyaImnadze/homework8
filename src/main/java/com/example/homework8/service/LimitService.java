package com.example.homework8.service;

import com.example.homework8.dto.request.DebitRequest;
import com.example.homework8.dto.request.RestoreRequest;
import com.example.homework8.dto.response.LimitResponse;
import com.example.homework8.entity.LimitAccount;
import com.example.homework8.entity.LimitOperation;
import com.example.homework8.entity.OperationType;
import com.example.homework8.exception.LimitException;
import com.example.homework8.exception.NotFoundException;
import com.example.homework8.exception.OperationException;
import com.example.homework8.mapper.LimitMapper;
import com.example.homework8.repository.LimitAccountRepository;
import com.example.homework8.repository.LimitOperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class LimitService {

    private final LimitAccountRepository accountRepository;
    private final LimitOperationRepository operationRepository;
    private final LimitMapper limitMapper;

    @Value("${limits.default-daily-limit}")
    private BigDecimal defaultDailyLimit;

    @Value("${limits.increase-interval-months}")
    private int increaseIntervalMonths;

    public LimitResponse getOrCreate(Long clientId) {
        LimitAccount acc = accountRepository.findById(clientId)
                .orElseGet(() -> createDefault(clientId));
        return limitMapper.toResponse(acc);
    }

    @Transactional
    public LimitResponse debit(Long clientId, DebitRequest request) {
        BigDecimal amount = request.amount();
        if (amount.signum() <= 0) throw new OperationException("Amount must be > 0", HttpStatus.BAD_REQUEST);

        UUID operationId = request.operationId();
        // исключение повторного списания
        operationRepository.findById(operationId)
                .ifPresent(op -> {
                    throw new OperationException(
                            "Operation with such an operationId=%s already exists".formatted(operationId),
                            HttpStatus.CONFLICT);
                });

        LimitAccount account = findLimitAccountByClientIdAndlock(clientId);

        if (account.getRemainingLimit().compareTo(amount) < 0) {
            throw new LimitException("Daily limit exceeded", HttpStatus.BAD_REQUEST);
        }

        account.setRemainingLimit(account.getRemainingLimit().subtract(amount));
        accountRepository.save(account);

        LimitOperation operation = new LimitOperation();
        operation.setOperationId(operationId);
        operation.setClientId(clientId);
        operation.setAmount(amount);
        operation.setType(OperationType.DEBIT);
        operationRepository.save(operation);

        return limitMapper.toResponse(account);
    }

    @Transactional
    public LimitResponse restore(Long clientId, RestoreRequest request) {

        UUID restoreOperationId = request.restoreOperationId();
        UUID operationId = request.operationId();
        // проверить что операция с таким id существует
        Optional<LimitOperation> existing = operationRepository.findByOperationId(operationId);
        // проверить что операция с новым id не существует
        operationRepository.findByOperationId(restoreOperationId).ifPresent(op -> {
            throw new OperationException("Operation with such an operationId=%s already exists"
                    .formatted(restoreOperationId), HttpStatus.CONFLICT);
        });
        if (existing.isPresent()) {
            LimitOperation op = existing.get();
            // сравнить, что операция относится к нужному клиенту
            boolean sameClient = Objects.equals(op.getClientId(), clientId);
            if (!sameClient) {
                throw new OperationException("This operation does not apply to the client with the id=%s"
                        .formatted(clientId), HttpStatus.CONFLICT);
            }
            // сравнить, что операция относится к типу DEBIT
            boolean sameType = op.getType() == OperationType.DEBIT;
            if (!sameType) {
                throw new OperationException("The operation with the id=%s has an unavailable recovery type"
                        .formatted(operationId), HttpStatus.CONFLICT);
            }

            LimitAccount account = findLimitAccountByClientIdAndlock(clientId);

            // сумма операции, которая откатывается
            BigDecimal amountTransaction = op.getAmount();

            // восстановление доступного суточного лимита на сумму откаченной операции
            BigDecimal newRemainingLimit = account.getRemainingLimit().add(amountTransaction);

            // проверка, что сумма не стала больше дневного лимита. если больше - восстанавливается до суточного лимита
            if (newRemainingLimit.compareTo(account.getRemainingLimit()) > 0) {
                account.setRemainingLimit(defaultDailyLimit);
            } else {
                account.setRemainingLimit(newRemainingLimit);
            }

            accountRepository.save(account);

            LimitOperation restoreLimitOperation = new LimitOperation();
            restoreLimitOperation.setOperationId(restoreOperationId);
            restoreLimitOperation.setClientId(clientId);
            restoreLimitOperation.setAmount(amountTransaction);
            restoreLimitOperation.setType(OperationType.RESTORE);
            restoreLimitOperation.setRelatedOperationId(operationId);
            operationRepository.save(restoreLimitOperation);

            return limitMapper.toResponse(account);
        } else {
            throw new NotFoundException("The operation with the id=%s not found".formatted(operationId));
        }
    }

    @Transactional
    public LimitResponse setDailyLimit(Long clientId, BigDecimal newTotal) {
        if (newTotal.signum() <= 0) throw new LimitException("Limit must be > 0", HttpStatus.BAD_REQUEST);

        LimitAccount account = findLimitAccountByClientIdAndlock(clientId);

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime nextAllowed = account.getLastResetLimitDate().plusMonths(increaseIntervalMonths);
        if (nextAllowed.isAfter(now)) {
            throw new LimitException(
                    "An increase in the limit is available no more than once every 2 months",
                    HttpStatus.BAD_REQUEST
            );
        }
        if (account.getDailyLimit().compareTo(newTotal) < 0) {
            account.setRemainingLimit(newTotal.subtract(account.getRemainingLimit()));
        } else {
            BigDecimal remainingLimit = account.getRemainingLimit();
            if (remainingLimit.compareTo(newTotal) >= 0) {
                account.setRemainingLimit(newTotal);
            }
        }
        account.setDailyLimit(newTotal);
        account.setLastResetLimitDate(OffsetDateTime.now());
        accountRepository.save(account);
        return limitMapper.toResponse(account);
    }

    private LimitAccount createDefault(Long clientId) {
        LimitAccount account = new LimitAccount();
        account.setClientId(clientId);
        account.setDailyLimit(defaultDailyLimit);
        account.setRemainingLimit(defaultDailyLimit);
        account.setLastResetLimitDate(OffsetDateTime.now());
        return accountRepository.save(account);
    }

    private LimitAccount findLimitAccountByClientIdAndlock(Long clientId) {
        return accountRepository.findByClientIdAndlock(clientId)
                .orElseThrow(() -> new NotFoundException("LimitAccount with clientId=%s not found".formatted(clientId)));
    }
}
