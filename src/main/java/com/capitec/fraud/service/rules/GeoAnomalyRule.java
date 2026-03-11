package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GeoAnomalyRule implements FraudRule {
    @Override public String code() { return "GEO_ANOMALY"; }
    @Override public String description() { return "Flags when the country changes within a short period (impossible travel)"; }

    @Override
    public RuleResult evaluate(Context ctx, TransactionEntity tx) {
        long windowSec = Long.parseLong(ctx.params().getOrDefault("windowSec", "7200").toString());
        List<TransactionEntity> recent = ctx.recentTx();
        Optional<TransactionEntity> prevOpt = recent.stream()
                .filter(t -> t.getTimestamp().isBefore(tx.getTimestamp()))
                .max(Comparator.comparing(TransactionEntity::getTimestamp));
        if (prevOpt.isEmpty()) return new RuleResult(code(), false, 0, "No history");
        TransactionEntity prev = prevOpt.get();
        boolean withinWindow = Duration.between(prev.getTimestamp(), tx.getTimestamp()).getSeconds() <= windowSec;
        boolean changedCountry = prev.getCountry() != null && tx.getCountry() != null && !prev.getCountry().equalsIgnoreCase(tx.getCountry());
        boolean hit = withinWindow && changedCountry;
        int score = hit ? 45 : 0;
        String reason = hit ? ("Country changed from " + prev.getCountry() + " to " + tx.getCountry() + " in " + Duration.between(prev.getTimestamp(), tx.getTimestamp())) : "OK";
        return new RuleResult(code(), hit, score, reason);
    }
}
