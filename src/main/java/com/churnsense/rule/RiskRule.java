package com.churnsense.rule;

import com.churnsense.model.Customer;

public interface RiskRule {
    String getRuleName();
    int getMaxPoints();
    RiskRuleResult evaluate(Customer customer);
}
