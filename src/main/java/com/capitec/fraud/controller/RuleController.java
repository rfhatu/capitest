package com.capitec.fraud.controller;

import com.capitec.fraud.service.RuleEngine;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/rules")
public class RuleController {
    private final RuleEngine engine;
    public RuleController(RuleEngine engine) { this.engine = engine; }

    @GetMapping
    public Map<String, Object> current(){
        return Map.of("enabled", engine.enabledRules(), "params", engine.currentParams());
    }
}
