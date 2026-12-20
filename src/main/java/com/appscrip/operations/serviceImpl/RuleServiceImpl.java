
package com.appscrip.operations.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.appscrip.operations.entity.AlertRule;
import com.appscrip.operations.repository.AlertRuleRepository;
import com.appscrip.operations.service.RuleService;

@Service
public class RuleServiceImpl implements RuleService {

    private final AlertRuleRepository ruleRepository;

    public RuleServiceImpl(AlertRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    @Override
    public AlertRule createRule(AlertRule rule) {
        return ruleRepository.save(rule);
    }

    @Override
    public List<AlertRule> getAllRules() {
        return ruleRepository.findAll();
    }

    @Override
    public AlertRule getRuleById(Long id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rule not found"));
    }
}
