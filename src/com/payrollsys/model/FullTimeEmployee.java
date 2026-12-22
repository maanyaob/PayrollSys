package com.payrollsys.model;

import com.payrollsys.enums.Department;
import com.payrollsys.enums.Grade;
import com.payrollsys.enums.PerformanceRating;
import com.payrollsys.exceptions.InvalidSalaryException;

public class FullTimeEmployee extends Employee {

    public FullTimeEmployee(String id, String name, Department dept, Grade grade,
                            double baseSalary, PerformanceRating rating) throws InvalidSalaryException {
        super(id, name, dept, grade, baseSalary, rating);
    }

    @Override
    public double calculateSalary() {
        double gross    = getBaseSalary() * getGrade().getMultiplier();
        double prorated = (getAttendance().getDaysPresent() / (double) getAttendance().getWorkingDays()) * gross;
        double bonus    = prorated * getRating().getBonusMultiplier();
        return prorated + bonus;
    }
}
