package com.payrollsys.enums;

public enum Grade {
    L1(1.0), L2(1.2), L3(1.4), L4(1.6), L5(2.0);

    private final double multiplier;

    Grade(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
