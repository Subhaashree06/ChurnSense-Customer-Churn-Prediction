package com.churnsense.model;

public enum RiskLevel {
    LOW("Low Risk", "badge-success", "#10b981", "Score 0-30: Stable relationship, minimal attrition signals."),
    MEDIUM("Medium Risk", "badge-warning", "#f59e0b", "Score 31-60: Noticeable dissatisfaction or friction detected."),
    HIGH("High Risk", "badge-danger", "#ef4444", "Score 61-100: Critical flight risk requiring immediate retention action.");

    private final String displayName;
    private final String badgeClass;
    private final String colorHex;
    private final String defaultDescription;

    RiskLevel(String displayName, String badgeClass, String colorHex, String defaultDescription) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.colorHex = colorHex;
        this.defaultDescription = defaultDescription;
    }

    public static RiskLevel fromScore(int score) {
        if (score <= 30) {
            return LOW;
        } else if (score <= 60) {
            return MEDIUM;
        } else {
            return HIGH;
        }
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public String getColorHex() {
        return colorHex;
    }

    public String getDefaultDescription() {
        return defaultDescription;
    }
}
