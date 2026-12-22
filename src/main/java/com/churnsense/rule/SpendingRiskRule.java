package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class SpendingRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Monthly Spending Sensitivity Rule";
    }

    @Override
    public int getMaxPoints() {
        return 15;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        double monthly = customer.getMonthlyCharges() != null ? customer.getMonthlyCharges() : 0.0;
        if (monthly > 80.0) {
            return new RiskRuleResult(
                    getRuleName(),
                    15,
                    "High Monthly Charges: $" + String.format("%.2f", monthly) + "/mo (+15 pts)",
                    "Premium expenditure triggers acute price sensitivity and competitor plan comparisons.",
                    true
            );
        } else if (monthly > 65.0) {
            return new RiskRuleResult(
                    getRuleName(),
                    8,
                    "Moderate-High Monthly Charges: $" + String.format("%.2f", monthly) + "/mo (+8 pts)",
                    "Substantial monthly spend creates vulnerability to discount offerings from rivals.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
