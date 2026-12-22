package com.churnsense.rule;

public class RiskRuleResult {
    private final String ruleName;
    private final int points;
    private final String factorTitle;
    private final String explanation;
    private final boolean triggered;

    public RiskRuleResult(String ruleName, int points, String factorTitle, String explanation, boolean triggered) {
        this.ruleName = ruleName;
        this.points = points;
        this.factorTitle = factorTitle;
        this.explanation = explanation;
        this.triggered = triggered;
    }

    public static RiskRuleResult notTriggered(String ruleName) {
        return new RiskRuleResult(ruleName, 0, "", "", false);
    }

    public String getRuleName() {
        return ruleName;
    }

    public int getPoints() {
        return points;
    }

    public String getFactorTitle() {
        return factorTitle;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isTriggered() {
        return triggered;
    }
}
