package com.example.homework8.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "limit_operation")
@EntityListeners(AuditingEntityListener.class)
public class LimitOperation {

    @Id
    @Column(name = "operation_id")
    private UUID operationId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private OperationType type;

    @Column(name = "related_operation_id")
    private UUID relatedOperationId;

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof LimitOperation)) {
            return false;
        }

        final var other = (LimitOperation) o;

        return operationId != null && operationId.equals(other.getOperationId());
    }

    @Override
    public String toString() {
        return this.getClass().getName() + " id=[" + operationId + "]";
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
