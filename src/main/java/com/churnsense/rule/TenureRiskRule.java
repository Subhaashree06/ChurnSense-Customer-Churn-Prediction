package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class TenureRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Subscription Tenure Stability Rule";
    }

    @Override
    public int getMaxPoints() {
        return 20;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        int tenure = customer.getTenure() != null ? customer.getTenure() : 12;
        if (tenure < 6) {
            return new RiskRuleResult(
                    getRuleName(),
                    20,
                    "Early Lifecycle: < 6 Months (+20 pts)",
                    "Customer has been active for only " + tenure + " month(s), which is the most volatile churn window.",
                    true
            );
        } else if (tenure <= 12) {
            return new RiskRuleResult(
                    getRuleName(),
                    10,
                    "First-Year Account: 6-12 Months (+10 pts)",
                    "Customer has not yet reached the 1-year loyalty consolidation threshold.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
