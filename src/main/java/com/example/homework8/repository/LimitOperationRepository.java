package com.example.homework8.repository;

import com.example.homework8.entity.LimitOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LimitOperationRepository extends JpaRepository<LimitOperation, UUID> {

    Optional<LimitOperation> findByOperationId(UUID operationId);

}
