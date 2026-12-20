package com.appscrip.operations.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appscrip.operations.entity.AlertRule;
import com.appscrip.operations.entity.RuleType;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    List<AlertRule> findByEnabledTrue();

    List<AlertRule> findByRuleType(RuleType ruleType);

}