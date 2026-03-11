package com.capitec.fraud.controller;

import com.capitec.fraud.domain.FraudAlertEntity;
import com.capitec.fraud.dto.FraudAlertView;
import com.capitec.fraud.repository.FraudAlertRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fraud-alerts")
public class FraudAlertController {

    private final FraudAlertRepository repo;

    public FraudAlertController(FraudAlertRepository repo) { this.repo = repo; }

    @GetMapping
    public List<FraudAlertView> find(@RequestParam String accountId,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to){
        return repo.findByAccountIdAndCreatedAtBetweenOrderByCreatedAtDesc(accountId, from, to)
                .stream().map(this::map).toList();
    }

    private FraudAlertView map(FraudAlertEntity e){
        return new FraudAlertView(e.getId(), e.getTransactionId(), e.getAccountId(), e.getRiskScore(), e.getSummary(), e.getFlagsJson(), e.getCreatedAt());
    }
}
