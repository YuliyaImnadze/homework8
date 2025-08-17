package com.example.homework8.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "limit_account")
public class LimitAccount {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "daily_limit", nullable = false)
    private BigDecimal dailyLimit;

    @Column(name = "remaining_limit", nullable = false)
    private BigDecimal remainingLimit;

    @Column(name = "last_reset_limit_date", nullable = false)
    private OffsetDateTime lastResetLimitDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof LimitAccount)) {
            return false;
        }

        final var other = (LimitAccount) o;

        return clientId != null && clientId.equals(other.getClientId());
    }

    @Override
    public String toString() {
        return this.getClass().getName() + " id=[" + clientId + "]";
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
