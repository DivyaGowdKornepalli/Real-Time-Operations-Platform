
package com.appscrip.operations.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.appscrip.operations.entity.AlertRule;
import com.appscrip.operations.service.RuleService;

@RestController
@RequestMapping("/api/rules")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @PostMapping
    public AlertRule createRule(@RequestBody AlertRule rule) {
        return ruleService.createRule(rule);
    }

    @GetMapping
    public List<AlertRule> getAllRules() {
        return ruleService.getAllRules();
    }

    @GetMapping("/{id}")
    public AlertRule getRuleById(@PathVariable Long id) {
        return ruleService.getRuleById(id);
    }
}
