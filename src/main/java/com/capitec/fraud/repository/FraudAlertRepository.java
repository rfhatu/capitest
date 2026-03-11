package com.capitec.fraud.repository;

import com.capitec.fraud.domain.FraudAlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FraudAlertRepository extends JpaRepository<FraudAlertEntity, UUID> {
    List<FraudAlertEntity> findByAccountIdAndCreatedAtBetweenOrderByCreatedAtDesc(String accountId, Instant start, Instant end);
}
