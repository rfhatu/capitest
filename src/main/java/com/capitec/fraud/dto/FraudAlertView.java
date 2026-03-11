package com.capitec.fraud.dto;

import java.time.Instant;
import java.util.UUID;

public record FraudAlertView(
        UUID id,
        UUID transactionId,
        String accountId,
        int riskScore,
        String summary,
        String flagsJson,
        Instant createdAt
) {}
