package com.edwardjones.droolsdemo.controller;


import com.edwardjones.droolsdemo.services.RuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rules")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @PostMapping("/append")
    public ResponseEntity<?> addRule(@RequestBody AddRuleRequest req) throws IOException {
        ruleService.addRuleToSingleFile(req.ruleBody());
        return ResponseEntity.ok(Map.of("status", "added"));
    }

    @GetMapping("/all")
    public ResponseEntity<?> listRules() {
        try {
            List<Map<String, String>> rules = ruleService.listRules();
            return ResponseEntity.ok(rules);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Drools build failed",
                    "details", ex.getMessage()
            ));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Unexpected failure in listRules",
                    "details", ex.toString()
            ));
        }
    }

    public record AddRuleRequest(String ruleName, String ruleBody) {}
}
