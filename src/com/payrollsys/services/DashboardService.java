package com.payrollsys.services;

import com.payrollsys.enums.Department;
import com.payrollsys.enums.PerformanceRating;
import com.payrollsys.model.Employee;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardService {

    public List<Employee> filterByDepartment(List<Employee> list, Department dept) {
        return list.stream()
                .filter(e -> e.getDepartment() == dept)
                .collect(Collectors.toList());
    }

    public List<Employee> filterByRating(List<Employee> list, PerformanceRating rating) {
        return list.stream()
                .filter(e -> e.getRating() == rating)
                .collect(Collectors.toList());
    }

    public List<Employee> sortBySalaryDesc(List<Employee> list) {
        return list.stream()
                .sorted(Comparator.comparingDouble(Employee::calculateSalary).reversed()
                        .thenComparing(Employee::getName))
                .collect(Collectors.toList());
    }

    public List<Employee> sortByNameAsc(List<Employee> list) {
        return list.stream()
                .sorted(Comparator.comparing(Employee::getName))
                .collect(Collectors.toList());
    }

    public List<Employee> search(List<Employee> list, String keyword) {
        return list.stream()
                .filter(e -> e.getName().toLowerCase().contains(keyword.toLowerCase())
                          || e.getId().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void printEmployeeTable(List<Employee> list) {
        if (list.isEmpty()) {
            System.out.println("  No employees found.");
            return;
        }
        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("%-6s %-20s %-12s %-6s %-10s %-12s%n",
                "ID", "Name", "Department", "Grade", "Rating", "Net Salary");
        System.out.println("-----------------------------------------------------------------------");
        int rank = 1;
        for (Employee e : list) {
            System.out.printf("%-6s %-20s %-12s %-6s %-10s %,12.2f%n",
                    e.getId(), e.getName(), e.getDepartment(),
                    e.getGrade(), e.getRating(), e.calculateNetSalary());
            rank++;
        }
        System.out.println("-----------------------------------------------------------------------");
    }
}
