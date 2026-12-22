package com.churnsense.service;

import com.churnsense.model.Customer;
import com.churnsense.model.RetentionAction;
import com.churnsense.model.RiskLevel;
import com.churnsense.repository.RetentionActionRepository;
import com.churnsense.rule.ChurnRiskRuleEngine;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ExplainabilityAndRetentionService {

    private final ChurnRiskRuleEngine ruleEngine;
    private final RetentionActionRepository retentionActionRepository;

    public ExplainabilityAndRetentionService(ChurnRiskRuleEngine ruleEngine,
                                             RetentionActionRepository retentionActionRepository) {
        this.ruleEngine = ruleEngine;
        this.retentionActionRepository = retentionActionRepository;
    }

    /**
     * Executes the Java rule engine and generates personalized retention strategies.
     */
    public void assessCustomerRiskAndRetention(Customer customer) {
        ChurnRiskRuleEngine.EvaluationSummary summary = ruleEngine.evaluate(customer);

        customer.setRiskScore(summary.getRiskScore());
        customer.setRiskLevel(summary.getRiskLevel());
        customer.setRiskFactors(String.join("; ", summary.getContributingFactors()));
        customer.setRiskExplanation(summary.getExplanation());
        customer.setAssessedAt(LocalDateTime.now());

        // Generate tailored retention strategy
        RetentionOffer offer = generateRetentionStrategy(customer, summary.getRiskLevel(), summary.getRiskScore());
        customer.setRetentionRecommendation(
                "Strategy: " + offer.getStrategicSummary() + "\n" +
                "Discount: " + offer.getDiscountOffer() + "\n" +
                "Loyalty Benefit: " + offer.getLoyaltyBenefit() + "\n" +
                "Priority Support: " + offer.getPrioritySupport()
        );

        // Update or insert RetentionAction record
        RetentionAction action = retentionActionRepository.findTopByCustomerIdOrderByCreatedAtDesc(customer.getCustomerId())
                .orElse(new RetentionAction());

        action.setCustomerId(customer.getCustomerId());
        action.setCustomerName(customer.getCustomerName());
        action.setRiskLevel(summary.getRiskLevel());
        action.setRiskScore(summary.getRiskScore());
        action.setRetentionStrategy(offer.getStrategicSummary());
        action.setDiscountOffer(offer.getDiscountOffer());
        action.setLoyaltyBenefit(offer.getLoyaltyBenefit());
        action.setPrioritySupport(offer.getPrioritySupport());

        retentionActionRepository.save(action);
    }

    /**
     * Generates rule-driven personalized retention recommendations.
     */
    public RetentionOffer generateRetentionStrategy(Customer customer, RiskLevel riskLevel, int riskScore) {
        String discount;
        String loyaltyPerk;
        String prioritySupport;
        String strategicSummary;

        if (riskLevel == RiskLevel.HIGH) {
            discount = "25% Discount on 12-Month Contract Renewal + $40 Bill Credit Voucher";
            loyaltyPerk = "Complimentary Speed Boost (+100 Mbps) & Free Premium Streaming Bundle (6 Months)";
            prioritySupport = "Dedicated Senior Retention Concierge with 1-Hour SLA & Proactive Technical Follow-up";
            strategicSummary = "Immediate proactive outbound intervention required. Offer contractual renewal package with high financial incentive to offset month-to-month cancellation propensity.";
        } else if (riskLevel == RiskLevel.MEDIUM) {
            discount = "15% Promotional Discount for Upgrading to an Annual Contract";
            loyaltyPerk = "Complimentary Tech Support Addon (6 Months) + 500 Loyalty Club Reward Points";
            prioritySupport = "Priority Queue Routing for Support Calls and Dedicated Account Health Review";
            strategicSummary = "Targeted value-add campaign. Resolve support complaints, incentivize contract lock-in, and stabilize broadband connection.";
        } else {
            discount = "5% Anniversary Loyalty Rebate on Next Billing Cycle";
            loyaltyPerk = "VIP Access to Annual Technology Hardware Upgrade Program";
            prioritySupport = "Standard 24/7 Premium Tier Support";
            strategicSummary = "Maintain proactive satisfaction check-ins and reward long-term account tenure.";
        }

        // Complaint friction adjustment
        if (customer.getComplaints() != null && customer.getComplaints() >= 2) {
            prioritySupport = "Executive Resolution Desk Case Assignment (Immediate Callback by Lead Service Manager)";
        }

        return new RetentionOffer(strategicSummary, discount, loyaltyPerk, prioritySupport);
    }

    public static class RetentionOffer {
        private final String strategicSummary;
        private final String discountOffer;
        private final String loyaltyBenefit;
        private final String prioritySupport;

        public RetentionOffer(String strategicSummary, String discountOffer, String loyaltyBenefit, String prioritySupport) {
            this.strategicSummary = strategicSummary;
            this.discountOffer = discountOffer;
            this.loyaltyBenefit = loyaltyBenefit;
            this.prioritySupport = prioritySupport;
        }

        public String getStrategicSummary() {
            return strategicSummary;
        }

        public String getDiscountOffer() {
            return discountOffer;
        }

        public String getLoyaltyBenefit() {
            return loyaltyBenefit;
        }

        public String getPrioritySupport() {
            return prioritySupport;
        }
    }
}
