package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;

public interface FraudRule {
    String code();
    String description();
    RuleResult evaluate(Context ctx, TransactionEntity tx);

    record RuleResult(String code, boolean hit, int score, String reason) {}

    record Context(java.util.List<TransactionEntity> recentTx, java.util.Map<String, Object> params) {}
}
