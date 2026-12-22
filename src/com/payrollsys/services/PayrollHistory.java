package com.payrollsys.services;

import com.payrollsys.model.Employee;

import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PayrollHistory {
    private Map<Month, List<Employee>> history = new HashMap<>();

    public void snapshotMonth(Month month, List<Employee> employees) {
        history.put(month, new ArrayList<>(employees));
    }

    public List<Employee> getMonth(Month month) {
        return history.getOrDefault(month, new ArrayList<>());
    }

    public void generateYearEndReport() {
        System.out.println("\n========================================");
        System.out.println("       YEAR-END CTC SUMMARY REPORT      ");
        System.out.println("========================================");
        double grandTotal = 0;
        for (Month month : Month.values()) {
            List<Employee> snap = history.getOrDefault(month, new ArrayList<>());
            if (snap.isEmpty()) continue;
            double total = snap.stream().mapToDouble(Employee::calculateSalary).sum();
            grandTotal += total;
            System.out.printf("%-12s : %,10.2f INR  (%d employees)%n", month, total, snap.size());
        }
        System.out.println("----------------------------------------");
        System.out.printf("GRAND TOTAL   : %,10.2f INR%n", grandTotal);
        System.out.println("========================================\n");
    }
}
