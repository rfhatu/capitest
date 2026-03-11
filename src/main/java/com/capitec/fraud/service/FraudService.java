package com.capitec.fraud.service;


import com.capitec.fraud.domain.FraudAlertEntity;
import com.capitec.fraud.domain.TransactionEntity;
import com.capitec.fraud.dto.TransactionEventRequest;
import com.capitec.fraud.repository.FraudAlertRepository;
import com.capitec.fraud.repository.TransactionRepository;
import com.capitec.fraud.service.rules.FraudRule; // <-- IMPORTANT: needed for the stream reference below
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class FraudService {

    private final TransactionRepository transactionRepository;
    private final FraudAlertRepository alertRepository;
    private final RuleEngine ruleEngine;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FraudService(TransactionRepository transactionRepository,
                        FraudAlertRepository alertRepository,
                        RuleEngine ruleEngine) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.ruleEngine = ruleEngine;
    }

    @Transactional
    public Result processEvent(TransactionEventRequest req) {
        // Idempotency based on externalId
        TransactionEntity tx = transactionRepository.findByExternalId(req.externalId())
                .orElseGet(TransactionEntity::new);

        if (tx.getId() == null) { // new transaction
            tx.setExternalId(req.externalId());
            tx.setAccountId(req.accountId());
            tx.setMerchantId(req.merchantId());
            tx.setMerchantCategory(req.merchantCategory());
            tx.setAmount(req.amount());
            tx.setCurrency(req.currency());
            tx.setTimestamp(req.timestamp());
            tx.setCountry(req.country());
            tx.setChannel(req.channel());
            tx.setDeviceId(req.deviceId());
            tx.setLocationLat(req.locationLat());
            tx.setLocationLon(req.locationLon());
            tx = transactionRepository.save(tx);
        }

        Instant from = req.timestamp().minusSeconds(24 * 3600);
        List<TransactionEntity> recent = transactionRepository
                .findByAccountIdAndTimestampBetweenOrderByTimestampDesc(
                        req.accountId(), from, req.timestamp()
                );

        var results = ruleEngine.evaluate(recent, tx);

        int totalScore = results.stream()
                .filter(FraudRule.RuleResult::hit)
                .mapToInt(FraudRule.RuleResult::score)
                .sum();

        boolean flagged = totalScore >= 50
                || results.stream().anyMatch(r -> r.hit() && r.score() >= 45);

        if (flagged) {
            FraudAlertEntity alert = new FraudAlertEntity();
            alert.setTransactionId(tx.getId());
            alert.setAccountId(tx.getAccountId());
            alert.setRiskScore(Math.min(100, totalScore));
            String summary = results.stream()
                    .filter(FraudRule.RuleResult::hit)
                    .map(r -> r.code() + ":" + r.reason())
                    .sorted()
                    .toList()
                    .toString();
            alert.setSummary(summary);
            try {
                alert.setFlagsJson(objectMapper.writeValueAsString(results));
            } catch (JsonProcessingException e) {
                alert.setFlagsJson("[]");
            }
            alert.setCreatedAt(Instant.now());
            alertRepository.save(alert);

            return new Result(tx.getId(), true, alert.getRiskScore(), alert.getSummary());
        }

        return new Result(tx.getId(), false, totalScore, "OK");
    }

    public record Result(UUID txId, boolean flagged, int score, String summary) {}
}