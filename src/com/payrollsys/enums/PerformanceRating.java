package com.payrollsys.enums;

public enum PerformanceRating {
    POOR(0.0), AVERAGE(0.05), GOOD(0.10), EXCELLENT(0.20);

    private final double bonusMultiplier;

    PerformanceRating(double bonusMultiplier) {
        this.bonusMultiplier = bonusMultiplier;
    }

    public double getBonusMultiplier() {
        return bonusMultiplier;
    }
}
