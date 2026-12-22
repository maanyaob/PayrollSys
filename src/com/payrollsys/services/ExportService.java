package com.payrollsys.services;

import com.payrollsys.model.Employee;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    public String exportAll(List<Employee> employees) throws IOException {
        String filename = "payroll_" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, java.nio.charset.StandardCharsets.UTF_8))) {
            writer.write("ID,Name,Department,Grade,Rating,Gross,Tax,PF,ESI,HealthIns,Net\n");
            for (Employee e : employees) {
                double gross = e.calculateSalary();
                double tax   = TaxCalculator.computeTax(gross * 12);
                double pf    = e.getBenefits().computePF(e.getBaseSalary());
                double esi   = e.getBenefits().computeESI(gross);
                double hi    = e.getBenefits().getHealthInsurance();
                double net   = gross - tax - pf - esi - hi;
                writer.write(String.format("%s,%s,%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%n",
                        e.getId(), e.getName(), e.getDepartment(), e.getGrade(),
                        e.getRating(), gross, tax, pf, esi, hi, net));
            }
        }
        return filename;
    }

    public String exportPayslip(Employee e) throws IOException {
        String filename = "payslip_" + e.getId() + "_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, java.nio.charset.StandardCharsets.UTF_8))) {
            double gross = e.calculateSalary();
            double tax   = TaxCalculator.computeTax(gross * 12);
            double pf    = e.getBenefits().computePF(e.getBaseSalary());
            double esi   = e.getBenefits().computeESI(gross);
            double hi    = e.getBenefits().getHealthInsurance();
            double net   = gross - tax - pf - esi - hi;

            writer.write("Field,Value\n");
            writer.write("Employee ID," + e.getId() + "\n");
            writer.write("Name," + e.getName() + "\n");
            writer.write("Department," + e.getDepartment() + "\n");
            writer.write("Grade," + e.getGrade() + "\n");
            writer.write("Performance Rating," + e.getRating() + "\n");
            writer.write(String.format("Gross Salary,%.2f%n", gross));
            writer.write(String.format("Income Tax (Monthly),%.2f%n", tax));
            writer.write(String.format("Provident Fund (12%%),%.2f%n", pf));
            writer.write(String.format("ESI (0.75%%),%.2f%n", esi));
            writer.write(String.format("Health Insurance,%.2f%n", hi));
            writer.write(String.format("Net Take-Home Pay,%.2f%n", net));
        }
        return filename;
    }
}
