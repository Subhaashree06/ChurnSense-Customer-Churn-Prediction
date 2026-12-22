package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class OnlineSecurityRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Online Security Ecosystem Rule";
    }

    @Override
    public int getMaxPoints() {
        return 5;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        String net = customer.getInternetService();
        String sec = customer.getOnlineSecurity();
        if (net != null && !net.equalsIgnoreCase("No") && "No".equalsIgnoreCase(sec)) {
            return new RiskRuleResult(
                    getRuleName(),
                    5,
                    "No Online Security Protection (+5 pts)",
                    "Lack of cybersecurity protection creates lower digital ecosystem stickiness.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
