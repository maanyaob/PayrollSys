package com.payrollsys.model;

import com.payrollsys.enums.Department;
import com.payrollsys.enums.Grade;
import com.payrollsys.enums.PerformanceRating;
import com.payrollsys.exceptions.InvalidSalaryException;

public class ContractEmployee extends Employee {
    private double contractFee;

    public ContractEmployee(String id, String name, Department dept, Grade grade,
                            double baseSalary, PerformanceRating rating,
                            double contractFee) throws InvalidSalaryException {
        super(id, name, dept, grade, baseSalary, rating);
        this.contractFee = contractFee;
    }

    @Override
    public double calculateSalary() {
        return contractFee * (1 - 0.10); // 10% TDS deduction
    }

    public double getContractFee() { return contractFee; }
}
