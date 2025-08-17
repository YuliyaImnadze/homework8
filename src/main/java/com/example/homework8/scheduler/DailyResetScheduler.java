package com.example.homework8.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DailyResetScheduler {

    private final JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void resetAll() {
        jdbcTemplate.update("""
            UPDATE limit_account
            SET remaining_limit = daily_limit
        """);
    }
}
