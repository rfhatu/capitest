package com.capitec.fraud.repository;

import com.capitec.fraud.domain.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    Optional<TransactionEntity> findByExternalId(String externalId);
    List<TransactionEntity> findByAccountIdAndTimestampBetweenOrderByTimestampDesc(String accountId, Instant start, Instant end);
    List<TransactionEntity> findTop10ByAccountIdOrderByTimestampDesc(String accountId);
}
