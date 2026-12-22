package com.churnsense.rule;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChurnRiskRuleEngine {

    private final List<RiskRule> rules;

    public ChurnRiskRuleEngine(List<RiskRule> rules) {
        this.rules = rules;
    }

    /**
     * Evaluates all business rules against a customer using Java Streams and OOP principles.
     */
    public EvaluationSummary evaluate(Customer customer) {
        if (customer == null) {
            return new EvaluationSummary(0, RiskLevel.LOW, Collections.emptyList(), "No customer data provided.", Collections.emptyList());
        }

        // Evaluate all rules via Java Streams
        List<RiskRuleResult> results = rules.stream()
                .map(rule -> rule.evaluate(customer))
                .filter(RiskRuleResult::isTriggered)
                .collect(Collectors.toList());

        // Sum points using Java Stream reduce / sum
        int rawScore = results.stream()
                .mapToInt(RiskRuleResult::getPoints)
                .sum();

        // Maximum score capped at 100
        int finalScore = Math.min(100, Math.max(0, rawScore));

        // Determine Risk Category based on pure Java threshold logic:
        // 0-30: Low Risk
        // 31-60: Medium Risk
        // 61-100: High Risk
        RiskLevel level = RiskLevel.fromScore(finalScore);

        // Contributing factors summary
        List<String> factorTitles = results.stream()
                .map(RiskRuleResult::getFactorTitle)
                .collect(Collectors.toList());

        // Synthesize transparent natural language explainability
        StringBuilder explanation = new StringBuilder();
        explanation.append("Customer assessed at ")
                   .append(finalScore)
                   .append("/100 Risk Score (")
                   .append(level.getDisplayName())
                   .append("). ");

        if (results.isEmpty()) {
            explanation.append("Account exhibits strong loyalty, stable contract commitment, and clean service ticket history.");
        } else {
            explanation.append("Key contributing churn risk factors: ");
            String factorDetails = results.stream()
                    .map(RiskRuleResult::getExplanation)
                    .collect(Collectors.joining(" "));
            explanation.append(factorDetails);
        }

        return new EvaluationSummary(finalScore, level, factorTitles, explanation.toString(), results);
    }

    public List<RiskRule> getRegisteredRules() {
        return Collections.unmodifiableList(rules);
    }

    public static class EvaluationSummary {
        private final int riskScore;
        private final RiskLevel riskLevel;
        private final List<String> contributingFactors;
        private final String explanation;
        private final List<RiskRuleResult> firedRules;

        public EvaluationSummary(int riskScore, RiskLevel riskLevel, List<String> contributingFactors,
                                 String explanation, List<RiskRuleResult> firedRules) {
            this.riskScore = riskScore;
            this.riskLevel = riskLevel;
            this.contributingFactors = contributingFactors;
            this.explanation = explanation;
            this.firedRules = firedRules;
        }

        public int getRiskScore() {
            return riskScore;
        }

        public RiskLevel getRiskLevel() {
            return riskLevel;
        }

        public List<String> getContributingFactors() {
            return contributingFactors;
        }

        public String getExplanation() {
            return explanation;
        }

        public List<RiskRuleResult> getFiredRules() {
            return firedRules;
        }
    }
}
