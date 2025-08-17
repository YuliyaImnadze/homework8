package com.example.homework8.forittests;

import com.example.homework8.entity.LimitAccount;
import com.example.homework8.mapper.LimitMapper;
import com.example.homework8.repository.LimitAccountRepository;
import com.example.homework8.repository.LimitOperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@IntegrationTest
public abstract class AbstractIntegrationTest {

    @Autowired
    protected LimitAccountRepository accountRepository;
    @Autowired
    protected LimitOperationRepository operationRepository;
    @Autowired
    protected LimitMapper limitMapper;
    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void cleanBd() {
        operationRepository.deleteAll();
        accountRepository.deleteAll();
    }

    protected LimitAccount createAndSafeLimitAccount() {
        LimitAccount limitAccount = new LimitAccount(1L, BigDecimal.valueOf(10000.00), BigDecimal.valueOf(7000.00),
                OffsetDateTime.now().minusMonths(3));
        return accountRepository.save(limitAccount);
    }
}
