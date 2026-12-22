package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class ComplaintRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Customer Complaints Friction Rule";
    }

    @Override
    public int getMaxPoints() {
        return 25;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        int complaints = customer.getComplaints() != null ? customer.getComplaints() : 0;
        if (complaints > 3) {
            return new RiskRuleResult(
                    getRuleName(),
                    25,
                    "High Complaints Volume: " + complaints + " tickets (+25 pts)",
                    "Severe service friction indicated by more than 3 logged support complaints.",
                    true
            );
        } else if (complaints >= 2) {
            return new RiskRuleResult(
                    getRuleName(),
                    15,
                    "Multiple Complaints: " + complaints + " tickets (+15 pts)",
                    "Recurring customer support complaints signal mounting dissatisfaction.",
                    true
            );
        } else if (complaints == 1) {
            return new RiskRuleResult(
                    getRuleName(),
                    5,
                    "Single Complaint Logged (+5 pts)",
                    "Customer has reported at least one service issue requiring resolution.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
