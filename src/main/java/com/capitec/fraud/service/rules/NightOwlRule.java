package com.capitec.fraud.service.rules;

import com.capitec.fraud.domain.TransactionEntity;

import java.time.*;
import java.util.Map;

public class NightOwlRule implements FraudRule {
    @Override public String code() { return "NIGHT_OWL"; }
    @Override public String description() { return "Flags transactions that occur at unusual hours"; }

    @Override
    public RuleResult evaluate(Context ctx, TransactionEntity tx) {
        int start = Integer.parseInt(ctx.params().getOrDefault("startHour", "0").toString());
        int end = Integer.parseInt(ctx.params().getOrDefault("endHour", "4").toString());
        // Assume Africa/Johannesburg if not provided
        String zoneId = ctx.params().getOrDefault("zone", "Africa/Johannesburg").toString();
        LocalTime time = LocalDateTime.ofInstant(tx.getTimestamp(), ZoneId.of(zoneId)).toLocalTime();
        boolean hit = !time.isBefore(LocalTime.of(start, 0)) && time.isBefore(LocalTime.of(end, 0));
        int score = hit ? 20 : 0;
        String reason = hit ? ("Transaction at " + time + " between " + start + "-" + end + "h") : "OK";
        return new RuleResult(code(), hit, score, reason);
    }
}
