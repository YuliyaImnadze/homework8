package com.example.homework8.repository;

import com.example.homework8.entity.LimitAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LimitAccountRepository extends JpaRepository<LimitAccount, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from LimitAccount a where a.clientId = :clientId")
    Optional<LimitAccount> findByClientIdAndlock(@Param("clientId") Long clientId);
}
