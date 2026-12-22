package com.payrollsys.model;

import com.payrollsys.enums.Department;
import com.payrollsys.enums.Grade;
import com.payrollsys.enums.PerformanceRating;
import com.payrollsys.exceptions.InvalidSalaryException;

public class PartTimeEmployee extends Employee {
    private double hourlyRate;
    private int hoursWorked;

    public PartTimeEmployee(String id, String name, Department dept, Grade grade,
                            double baseSalary, PerformanceRating rating,
                            double hourlyRate, int hoursWorked) throws InvalidSalaryException {
        super(id, name, dept, grade, baseSalary, rating);
        this.hourlyRate  = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculateSalary() {
        return hourlyRate * hoursWorked * getRating().getBonusMultiplier()
               + hourlyRate * hoursWorked; // base + bonus
    }

    public double getHourlyRate()  { return hourlyRate; }
    public int getHoursWorked()    { return hoursWorked; }
}
