package com.payrollsys.services;

public class TaxCalculator {

    public static double computeTax(double annualGross) {
        double tax;
        if (annualGross <= 250000)      tax = 0;
        else if (annualGross <= 500000)  tax = (annualGross - 250000) * 0.05;
        else if (annualGross <= 1000000) tax = 12500 + (annualGross - 500000) * 0.20;
        else                             tax = 112500 + (annualGross - 1000000) * 0.30;
        return (tax * 1.04) / 12; // Monthly tax with 4% cess
    }
}
