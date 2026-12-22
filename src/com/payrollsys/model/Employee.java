package com.payrollsys.model;

import com.payrollsys.enums.Department;
import com.payrollsys.enums.Grade;
import com.payrollsys.enums.PerformanceRating;
import com.payrollsys.exceptions.InvalidSalaryException;
import com.payrollsys.interfaces.IPayable;
import com.payrollsys.services.TaxCalculator;

public abstract class Employee implements Comparable<Employee>, IPayable {
    private String employeeId;
    private String name;
    private Department department;
    private Grade grade;
    private double baseSalary;
    private PerformanceRating rating;
    private AttendanceRecord attendance;
    private LeaveRecord leaveRecord;
    private Benefits benefits;

    public Employee(String employeeId, String name, Department department, Grade grade,
                    double baseSalary, PerformanceRating rating) throws InvalidSalaryException {
        if (baseSalary <= 0)
            throw new InvalidSalaryException("Salary cannot be negative or zero. Provided: " + baseSalary);
        this.employeeId  = employeeId;
        this.name        = name;
        this.department  = department;
        this.grade       = grade;
        this.baseSalary  = baseSalary;
        this.rating      = rating;
        this.attendance  = new AttendanceRecord();
        this.leaveRecord = new LeaveRecord(12);
        this.benefits    = new Benefits(1500.0);
    }

    public abstract double calculateSalary();

    @Override
    public double calculateGross() {
        return calculateSalary();
    }

    @Override
    public double calculateDeductions() {
        double gross = calculateSalary();
        double tax   = TaxCalculator.computeTax(gross * 12);
        return benefits.computeTotalDeductions(baseSalary, gross) + tax;
    }

    @Override
    public double calculateNetSalary() {
        return calculateGross() - calculateDeductions();
    }

    @Override
    public int compareTo(Employee other) {
        return Double.compare(this.calculateSalary(), other.calculateSalary());
    }

    // ---------- Getters & Setters ----------
    public String getId()               { return employeeId; }
    public String getName()             { return name; }
    public Department getDepartment()   { return department; }
    public Grade getGrade()             { return grade; }
    public double getBaseSalary()       { return baseSalary; }
    public PerformanceRating getRating(){ return rating; }
    public AttendanceRecord getAttendance() { return attendance; }
    public LeaveRecord getLeaveRecord() { return leaveRecord; }
    public Benefits getBenefits()       { return benefits; }

    public void setRating(PerformanceRating rating) { this.rating = rating; }
    public void setDepartment(Department dept)      { this.department = dept; }
    public void setGrade(Grade grade)               { this.grade = grade; }
    public void setBaseSalary(double sal) throws InvalidSalaryException {
        if (sal <= 0) throw new InvalidSalaryException("Salary cannot be negative or zero. Provided: " + sal);
        this.baseSalary = sal;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-20s | %s | %s | Rating: %s",
                employeeId, name, department, grade, rating);
    }
}
