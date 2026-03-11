package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class VelocityRule implements FraudRule {
    @Override public String code() { return "VELOCITY"; }
    @Override public String description() { return "Flags when too many transactions occur within a short time window"; }

    @Override
    public RuleResult evaluate(Context ctx, TransactionEntity tx) {
        Map<String, Object> p = ctx.params();
        int maxCount = Integer.parseInt(p.getOrDefault("maxCount", "5").toString());
        long windowSec = Long.parseLong(p.getOrDefault("windowSec", "300").toString());
        Instant windowStart = tx.getTimestamp().minusSeconds(windowSec);
        List<TransactionEntity> inWindow = ctx.recentTx().stream()
                .filter(t -> !t.getTimestamp().isBefore(windowStart) && !t.getTimestamp().isAfter(tx.getTimestamp()))
                .toList();
        boolean hit = inWindow.size() >= maxCount;
        int score = hit ? 40 + Math.min(30, (inWindow.size() - maxCount + 1) * 5) : 0;
        String reason = hit ? ("Transactions in last " + Duration.ofSeconds(windowSec) + ": " + inWindow.size()) : "OK";
        return new RuleResult(code(), hit, score, reason);
    }
}
