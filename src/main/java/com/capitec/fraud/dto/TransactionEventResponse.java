package com.capitec.fraud.dto;

import java.util.UUID;

public record TransactionEventResponse(
        UUID transactionId,
        boolean flagged,
        int riskScore,
        String summary
) {}
