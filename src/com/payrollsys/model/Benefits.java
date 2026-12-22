package com.payrollsys.model;

public class Benefits {
    private static final double PF_RATE = 0.12;
    private static final double ESI_RATE = 0.0075;
    private double healthInsurance;

    public Benefits(double healthInsurance) {
        this.healthInsurance = healthInsurance;
    }

    public double computePF(double basicSalary) {
        return basicSalary * PF_RATE;
    }

    public double computeESI(double grossSalary) {
        return grossSalary * ESI_RATE;
    }

    public double computeTotalDeductions(double basicSalary, double grossSalary) {
        return computePF(basicSalary) + computeESI(grossSalary) + healthInsurance;
    }

    public double getHealthInsurance() {
        return healthInsurance;
    }

    public void setHealthInsurance(double healthInsurance) {
        this.healthInsurance = healthInsurance;
    }
}
