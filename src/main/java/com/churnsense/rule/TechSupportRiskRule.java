package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class TechSupportRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Technical Support Coverage Rule";
    }

    @Override
    public int getMaxPoints() {
        return 10;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        String net = customer.getInternetService();
        String support = customer.getTechSupport();
        if (net != null && !net.equalsIgnoreCase("No") && "No".equalsIgnoreCase(support)) {
            return new RiskRuleResult(
                    getRuleName(),
                    10,
                    "No Technical Support Add-on (+10 pts)",
                    "Subscribed to broadband (" + net + ") without technical support assistance, increasing outage frustration.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
