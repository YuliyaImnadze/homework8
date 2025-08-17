package com.example.homework8.scheduler;

import com.example.homework8.forittests.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DailyResetSchedulerTest extends AbstractIntegrationTest {

    @Autowired
    private DailyResetScheduler scheduler;

    @Test
    void resetAllSetsRemainingEqualToDailyLimitForAllRows() {
        jdbcTemplate.update("""
            INSERT INTO limit_account (client_id, daily_limit, remaining_limit, last_reset_limit_date)
            VALUES (?, ?, ?, now())
        """, 1L, new BigDecimal("10000.00"), new BigDecimal("4000.00"));
        jdbcTemplate.update("""
            INSERT INTO limit_account (client_id, daily_limit, remaining_limit, last_reset_limit_date)
            VALUES (?, ?, ?, now())
        """, 2L, new BigDecimal("5000.00"), new BigDecimal("123.45"));

        scheduler.resetAll();

        Map<String, Object> row1 = jdbcTemplate.queryForMap(
                "SELECT daily_limit, remaining_limit FROM limit_account WHERE client_id = 1");
        Map<String, Object> row2 = jdbcTemplate.queryForMap(
                "SELECT daily_limit, remaining_limit FROM limit_account WHERE client_id = 2");

        assertEquals(new BigDecimal("10000.00"), row1.get("daily_limit"));
        assertEquals(new BigDecimal("10000.00"), row1.get("remaining_limit"));

        assertEquals(new BigDecimal("5000.00"), row2.get("daily_limit"));
        assertEquals(new BigDecimal("5000.00"), row2.get("remaining_limit"));
    }
}