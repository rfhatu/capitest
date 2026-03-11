package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;
import java.math.BigDecimal;
import java.util.Map;

public class AmountThresholdRule implements FraudRule {
    @Override public String code() { return "AMOUNT_THRESHOLD"; }
    @Override public String description() { return "Flags when amount exceeds configured threshold (optionally per category)"; }

    @Override
    public RuleResult evaluate(Context ctx, TransactionEntity tx) {
        Map<String, Object> p = ctx.params();
        BigDecimal defaultThreshold = new BigDecimal(p.getOrDefault("default", "10000").toString());
        if (tx.getAmount() == null) return new RuleResult(code(), false, 0, "No amount");
        BigDecimal threshold = defaultThreshold;
        if (tx.getMerchantCategory() != null) {
            Object catMap = p.get("perCategory." + tx.getMerchantCategory());
            if (catMap != null) threshold = new BigDecimal(catMap.toString());
        }
        boolean hit = tx.getAmount().compareTo(threshold) > 0;
        int score = hit ? Math.min(100, tx.getAmount().divide(threshold, 0, java.math.RoundingMode.UP).intValue() * 10) : 0;
        String reason = hit ? "Amount " + tx.getAmount() + " exceeds threshold " + threshold : "OK";
        return new RuleResult(code(), hit, score, reason);
    }
}
