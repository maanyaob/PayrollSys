package com.payrollsys.interfaces;

public interface IPayable {
    double calculateGross();
    double calculateDeductions();
    double calculateNetSalary();
}
