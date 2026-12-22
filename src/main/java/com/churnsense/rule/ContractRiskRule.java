package com.churnsense.rule;

import com.churnsense.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class ContractRiskRule implements RiskRule {

    @Override
    public String getRuleName() {
        return "Contract Commitment Rule";
    }

    @Override
    public int getMaxPoints() {
        return 25;
    }

    @Override
    public RiskRuleResult evaluate(Customer customer) {
        String contract = customer.getContract();
        if ("Month-to-month".equalsIgnoreCase(contract)) {
            return new RiskRuleResult(
                    getRuleName(),
                    25,
                    "Month-to-month Contract (+25 pts)",
                    "Month-to-month agreement provides zero switching barrier and highest cancellation freedom.",
                    true
            );
        } else if ("One year".equalsIgnoreCase(contract)) {
            return new RiskRuleResult(
                    getRuleName(),
                    8,
                    "One-year Contract (+8 pts)",
                    "Customer has moderate contractual commitment with upcoming renewal cycle.",
                    true
            );
        }
        return RiskRuleResult.notTriggered(getRuleName());
    }
}
