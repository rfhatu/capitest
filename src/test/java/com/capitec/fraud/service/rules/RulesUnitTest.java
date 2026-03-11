package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RulesUnitTest {

    @Test
    void amountRuleFlagsWhenExceeds(){
        AmountThresholdRule rule = new AmountThresholdRule();
        TransactionEntity tx = new TransactionEntity();
        tx.setAmount(new BigDecimal("20000"));
        tx.setTimestamp(Instant.now());
        var res = rule.evaluate(new FraudRule.Context(List.of(), Map.of("default","15000")), tx);
        assertTrue(res.hit());
        assertTrue(res.score() > 0);
    }

    @Test
    void velocityRuleCountsInWindow(){
        VelocityRule rule = new VelocityRule();
        Instant now = Instant.now();
        var recent = java.util.stream.IntStream.range(0,5).mapToObj(i -> {
            TransactionEntity t = new TransactionEntity();
            t.setTimestamp(now.minusSeconds(60L * i));
            return t;
        }).toList();
        TransactionEntity tx = new TransactionEntity();
        tx.setTimestamp(now);
        var res = rule.evaluate(new FraudRule.Context(recent, Map.of("maxCount","5","windowSec","300")), tx);
        assertTrue(res.hit());
    }
}
