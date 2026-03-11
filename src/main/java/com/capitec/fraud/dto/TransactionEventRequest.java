package com.capitec.fraud.dto;

import com.capitec.fraud.domain.TxChannel;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionEventRequest(
        @NotBlank String externalId,
        @NotBlank String accountId,
        String merchantId,
        String merchantCategory,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount,
        @NotBlank String currency,
        @NotNull Instant timestamp,
        String country,
        @NotNull TxChannel channel,
        String deviceId,
        Double locationLat,
        Double locationLon
) {}
