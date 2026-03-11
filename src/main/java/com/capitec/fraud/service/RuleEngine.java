package com.capitec.fraud.service;

import com.capitec.fraud.domain.TransactionEntity;
import com.capitec.fraud.service.rules.*;
import com.example.fraud.service.rules.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class RuleEngine {

    private final Map<String, FraudRule> registry = new LinkedHashMap<>();
    private final Map<String, Map<String, Object>> ruleParams; // code -> params

    public RuleEngine(@Value("${fraud.rules.enabled:AMOUNT_THRESHOLD,VELOCITY,GEO_ANOMALY,NIGHT_OWL}") String enabled,
                      @Value("${fraud.rules.params.AMOUNT_THRESHOLD.default:15000}") String amountDefault,
                      @Value("${fraud.rules.params.VELOCITY.maxCount:5}") String velMax,
                      @Value("${fraud.rules.params.VELOCITY.windowSec:300}") String velWindow,
                      @Value("${fraud.rules.params.GEO_ANOMALY.windowSec:7200}") String geoWindow,
                      @Value("${fraud.rules.params.NIGHT_OWL.startHour:0}") String nightStart,
                      @Value("${fraud.rules.params.NIGHT_OWL.endHour:4}") String nightEnd,
                      @Value("${fraud.rules.params.NIGHT_OWL.zone:Africa/Johannesburg}") String nightZone
    ) {
        // Register built-in rules
        List<FraudRule> rules = List.of(
                new AmountThresholdRule(), new VelocityRule(), new GeoAnomalyRule(), new NightOwlRule()
        );
        for (FraudRule r : rules) registry.put(r.code(), r);
        Set<String> active = Arrays.stream(enabled.split(",")).map(String::trim).collect(Collectors.toCollection(LinkedHashSet::new));
        // Params
        Map<String, Map<String, Object>> p = new HashMap<>();
        p.put("AMOUNT_THRESHOLD", Map.of("default", amountDefault));
        p.put("VELOCITY", Map.of("maxCount", velMax, "windowSec", velWindow));
        p.put("GEO_ANOMALY", Map.of("windowSec", geoWindow));
        p.put("NIGHT_OWL", Map.of("startHour", nightStart, "endHour", nightEnd, "zone", nightZone));
        this.ruleParams = p;
        // filter registry to active
        registry.keySet().retainAll(active);
    }

    public List<FraudRule.RuleResult> evaluate(List<TransactionEntity> recent, TransactionEntity tx){
        FraudRule.Context ctx = new FraudRule.Context(recent, Collections.unmodifiableMap(ruleParams.getOrDefault("GLOBAL", Map.of())));
        List<FraudRule.RuleResult> results = new ArrayList<>();
        for (FraudRule rule : registry.values()) {
            Map<String, Object> params = ruleParams.getOrDefault(rule.code(), Map.of());
            FraudRule.Context c = new FraudRule.Context(recent, params);
            results.add(rule.evaluate(c, tx));
        }
        return results;
    }

    public Map<String, Map<String, Object>> currentParams(){ return Collections.unmodifiableMap(ruleParams); }
    public Set<String> enabledRules(){ return Collections.unmodifiableSet(registry.keySet()); }
}
