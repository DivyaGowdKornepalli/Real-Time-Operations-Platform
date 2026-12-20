package com.appscrip.operations.service;

import java.util.List;

import com.appscrip.operations.entity.AlertRule;

public interface RuleService {

    AlertRule createRule(AlertRule rule);

    List<AlertRule> getAllRules();

    AlertRule getRuleById(Long id);

}