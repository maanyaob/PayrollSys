import com.payrollsys.auth.AccessGuard;
import com.payrollsys.auth.UserSession;
import com.payrollsys.enums.*;
import com.payrollsys.exceptions.*;
import com.payrollsys.model.*;
import com.payrollsys.services.*;

import java.io.IOException;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    private static final List<Employee> employees = new ArrayList<>();
    private static final PayrollHistory history   = new PayrollHistory();
    private static final DashboardService dashboard = new DashboardService();
    private static final ExportService exporter  = new ExportService();
    private static final Scanner sc = new Scanner(System.in);

    // Pending leave requests: Map<EmployeeID, daysRequested>
    private static final Map<String, Integer> pendingLeaveRequests = new LinkedHashMap<>();

    public static void main(String[] args) {
        printBanner();
        loadSampleData();
        loginMenu();
        mainMenu();
    }

    // ─────────────────────────────────────────────
    //  Banner
    // ─────────────────────────────────────────────
    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Payroll System – Employee Payroll      ║");
        System.out.println("║             Management System            ║");
        System.out.println("║    OOP Java Project | Semester IV        ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Sample data
    // ─────────────────────────────────────────────
    private static void loadSampleData() {
        try {
            // Full-time employees
            FullTimeEmployee e1 = new FullTimeEmployee("E001", "Arjun Mehta",
                    Department.ENGINEERING, Grade.L4, 60000, PerformanceRating.GOOD);
            fillAttendance(e1, 24);

            FullTimeEmployee e2 = new FullTimeEmployee("E002", "Priya Sharma",
                    Department.ENGINEERING, Grade.L3, 45000, PerformanceRating.EXCELLENT);
            fillAttendance(e2, 26);

            FullTimeEmployee e3 = new FullTimeEmployee("E003", "Ravi Kumar",
                    Department.HR, Grade.L2, 35000, PerformanceRating.AVERAGE);
            fillAttendance(e3, 22);

            FullTimeEmployee e4 = new FullTimeEmployee("E004", "Sneha Patel",
                    Department.FINANCE, Grade.L3, 48000, PerformanceRating.GOOD);
            fillAttendance(e4, 25);

            // Part-time employee
            PartTimeEmployee e5 = new PartTimeEmployee("E005", "Rahul Joshi",
                    Department.SALES, Grade.L1, 15000, PerformanceRating.AVERAGE, 500, 80);

            // Contract employee
            ContractEmployee e6 = new ContractEmployee("E006", "Meera Nair",
                    Department.ENGINEERING, Grade.L2, 40000, PerformanceRating.GOOD, 75000);

            employees.addAll(Arrays.asList(e1, e2, e3, e4, e5, e6));

            // Snapshot April into payroll history
            history.snapshotMonth(Month.APRIL, employees);

            // Add some sample pending leave requests
            pendingLeaveRequests.put("E001", 3);
            pendingLeaveRequests.put("E003", 5);

        } catch (InvalidSalaryException e) {
            System.out.println("Error loading sample data: " + e.getMessage());
        }
    }

    private static void fillAttendance(FullTimeEmployee emp, int presentDays) {
        AttendanceRecord ar = emp.getAttendance();
        for (int i = 0; i < presentDays; i++)   ar.addDay(DayStatus.PRESENT);
        for (int i = presentDays; i < 26; i++)   ar.addDay(DayStatus.ABSENT);
    }

    // ─────────────────────────────────────────────
    //  Login
    // ─────────────────────────────────────────────
    private static void loginMenu() {
        System.out.println("Available demo accounts:");
        System.out.println("  1. admin   → HR_ADMIN");
        System.out.println("  2. manager → MANAGER");
        System.out.println("  3. emp     → EMPLOYEE");
        System.out.print("\nUsername: ");
        String user = sc.nextLine().trim().toLowerCase();

        UserRole role;
        switch (user) {
            case "admin":   role = UserRole.HR_ADMIN; break;
            case "manager": role = UserRole.MANAGER;  break;
            default:        role = UserRole.EMPLOYEE; user = "emp"; break;
        }

        UserSession.getInstance().login(user, role);
        System.out.println("\n✓ Logged in as " + user + " [" + role + "]\n");
    }

    // ─────────────────────────────────────────────
    //  Main Menu
    // ─────────────────────────────────────────────
    private static void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║               MAIN MENU                  ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ 1.  View All Employees                   ║");
            System.out.println("║ 2.  Generate Payslip                     ║");
            System.out.println("║ 3.  Search / Filter / Sort               ║");
            System.out.println("║ 4.  Add New Employee       [ADMIN]       ║");
            System.out.println("║ 5.  Update Performance     [ADMIN]       ║");
            System.out.println("║ 6.  Apply Leave                          ║");
            System.out.println("║ 7.  Payroll History Report               ║");
            System.out.println("║ 8.  Export Payroll CSV     [ADMIN]       ║");
            System.out.println("║ 9.  Tax Calculator Demo                  ║");
            System.out.println("║ 10. Team Salary Summary    [MANAGER]     ║");
            System.out.println("║ 11. Approve / Reject Leave [MANAGER]     ║");
            System.out.println("║ 12. Performance Overview   [MANAGER]     ║");
            System.out.println("║ 13. Promote Employee       [MANAGER]     ║");
            System.out.println("║ 0.  Logout & Exit                        ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("Choice: ");

            String choice = sc.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1":  viewAllEmployees();              break;
                case "2":  generatePayslip();               break;
                case "3":  searchFilterSort();              break;
                case "4":  addEmployee();                   break;
                case "5":  updatePerformance();             break;
                case "6":  applyLeave();                    break;
                case "7":  history.generateYearEndReport(); break;
                case "8":  exportPayroll();                 break;
                case "9":  taxDemo();                       break;
                case "10": teamSalarySummary();             break;
                case "11": approveRejectLeave();            break;
                case "12": performanceOverview();           break;
                case "13": promoteEmployee();               break;
                case "0":
                    running = false;
                    System.out.println("Goodbye! Session ended.");
                    UserSession.getInstance().logout();
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    // ─────────────────────────────────────────────
    //  Option 1 – View all employees
    // ─────────────────────────────────────────────
    private static void viewAllEmployees() {
        System.out.println("=== ALL EMPLOYEES ===");
        dashboard.printEmployeeTable(employees);
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Option 2 – Payslip
    // ─────────────────────────────────────────────
    private static void generatePayslip() {
        System.out.print("Enter Employee ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Employee emp = findEmployee(id);
        if (emp == null) { System.out.println("Employee not found.\n"); return; }

        double gross = emp.calculateSalary();
        double tax   = com.payrollsys.services.TaxCalculator.computeTax(gross * 12);
        double pf    = emp.getBenefits().computePF(emp.getBaseSalary());
        double esi   = emp.getBenefits().computeESI(gross);
        double hi    = emp.getBenefits().getHealthInsurance();
        double net   = gross - tax - pf - esi - hi;

        System.out.println("\n=========================================");
        System.out.println("          PAYROLLSYS - PAYSLIP           ");
        System.out.println("=========================================");
        System.out.printf("Employee ID   : %s%n", emp.getId());
        System.out.printf("Name          : %s%n", emp.getName());
        System.out.printf("Department    : %s%n", emp.getDepartment());
        System.out.printf("Grade         : %s%n", emp.getGrade());
        System.out.printf("Rating        : %s%n", emp.getRating());
        System.out.printf("Type          : %s%n", emp.getClass().getSimpleName());
        System.out.println("-----------------------------------------");
        System.out.println("EARNINGS");
        System.out.printf("  Base Salary           : %,12.2f%n", emp.getBaseSalary());
        System.out.printf("  Gross (calculated)    : %,12.2f%n", gross);
        System.out.println("-----------------------------------------");
        System.out.println("DEDUCTIONS");
        System.out.printf("  PF (12%% of Basic)     : %,12.2f%n", pf);
        System.out.printf("  ESI (0.75%%)           : %,12.2f%n", esi);
        System.out.printf("  Health Insurance      : %,12.2f%n", hi);
        System.out.printf("  Income Tax (Monthly)  : %,12.2f%n", tax);
        System.out.printf("  Total Deductions      : %,12.2f%n", (pf + esi + hi + tax));
        System.out.println("-----------------------------------------");
        System.out.printf("NET TAKE-HOME PAY       : %,12.2f%n", net);
        System.out.println("=========================================\n");
    }

    // ─────────────────────────────────────────────
    //  Option 3 – Search / Filter / Sort
    // ─────────────────────────────────────────────
    private static void searchFilterSort() {
        System.out.println("--- Search / Filter / Sort ---");
        System.out.println("1. Search by name or ID");
        System.out.println("2. Filter by department");
        System.out.println("3. Filter by performance rating");
        System.out.println("4. Sort by salary (highest first)");
        System.out.println("5. Sort by name (A-Z)");
        System.out.print("Choice: ");
        String c = sc.nextLine().trim();
        System.out.println();

        switch (c) {
            case "1":
                System.out.print("Keyword: ");
                String kw = sc.nextLine().trim();
                dashboard.printEmployeeTable(dashboard.search(employees, kw));
                break;
            case "2":
                System.out.println("Departments: " + Arrays.toString(Department.values()));
                System.out.print("Enter department: ");
                try {
                    Department d = Department.valueOf(sc.nextLine().trim().toUpperCase());
                    dashboard.printEmployeeTable(dashboard.filterByDepartment(employees, d));
                } catch (IllegalArgumentException e) { System.out.println("Invalid department."); }
                break;
            case "3":
                System.out.println("Ratings: " + Arrays.toString(PerformanceRating.values()));
                System.out.print("Enter rating: ");
                try {
                    PerformanceRating r = PerformanceRating.valueOf(sc.nextLine().trim().toUpperCase());
                    dashboard.printEmployeeTable(dashboard.filterByRating(employees, r));
                } catch (IllegalArgumentException e) { System.out.println("Invalid rating."); }
                break;
            case "4":
                dashboard.printEmployeeTable(dashboard.sortBySalaryDesc(employees));
                break;
            case "5":
                dashboard.printEmployeeTable(dashboard.sortByNameAsc(employees));
                break;
            default:
                System.out.println("Invalid choice.");
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Option 4 – Add employee (HR_ADMIN only)
    // ─────────────────────────────────────────────
    private static void addEmployee() {
        try {
            AccessGuard.checkPermission(UserRole.HR_ADMIN);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.println("--- Add New Employee ---");
        System.out.print("Employee ID   : "); String id   = sc.nextLine().trim().toUpperCase();
        System.out.print("Name          : "); String name = sc.nextLine().trim();

        System.out.println("Type (1=FullTime, 2=PartTime, 3=Contract): ");
        String type = sc.nextLine().trim();

        System.out.println("Department " + Arrays.toString(Department.values()) + ": ");
        Department dept;
        try { dept = Department.valueOf(sc.nextLine().trim().toUpperCase()); }
        catch (Exception e) { System.out.println("Invalid dept.\n"); return; }

        System.out.println("Grade " + Arrays.toString(Grade.values()) + ": ");
        Grade grade;
        try { grade = Grade.valueOf(sc.nextLine().trim().toUpperCase()); }
        catch (Exception e) { System.out.println("Invalid grade.\n"); return; }

        System.out.print("Base Salary   : "); double base;
        try { base = Double.parseDouble(sc.nextLine().trim()); }
        catch (Exception e) { System.out.println("Invalid number.\n"); return; }

        System.out.println("Rating " + Arrays.toString(PerformanceRating.values()) + ": ");
        PerformanceRating rating;
        try { rating = PerformanceRating.valueOf(sc.nextLine().trim().toUpperCase()); }
        catch (Exception e) { System.out.println("Invalid rating.\n"); return; }

        try {
            Employee emp;
            if ("2".equals(type)) {
                System.out.print("Hourly Rate   : "); double hr = Double.parseDouble(sc.nextLine().trim());
                System.out.print("Hours Worked  : "); int hw = Integer.parseInt(sc.nextLine().trim());
                emp = new PartTimeEmployee(id, name, dept, grade, base, rating, hr, hw);
            } else if ("3".equals(type)) {
                System.out.print("Contract Fee  : "); double cf = Double.parseDouble(sc.nextLine().trim());
                emp = new ContractEmployee(id, name, dept, grade, base, rating, cf);
            } else {
                FullTimeEmployee fte = new FullTimeEmployee(id, name, dept, grade, base, rating);
                System.out.print("Days Present (out of 26): ");
                int dp = Integer.parseInt(sc.nextLine().trim());
                fillAttendance(fte, Math.min(dp, 26));
                emp = fte;
            }
            employees.add(emp);
            System.out.println("✓ Employee " + name + " added successfully.\n");
        } catch (InvalidSalaryException e) {
            System.out.println("✗ " + e.getMessage() + "\n");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage() + "\n");
        }
    }

    // ─────────────────────────────────────────────
    //  Option 5 – Update performance (HR_ADMIN)
    // ─────────────────────────────────────────────
    private static void updatePerformance() {
        try {
            AccessGuard.checkPermission(UserRole.HR_ADMIN);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.print("Employee ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Employee emp = findEmployee(id);
        if (emp == null) { System.out.println("Employee not found.\n"); return; }

        System.out.println("Ratings: " + Arrays.toString(PerformanceRating.values()));
        System.out.print("New Rating: ");
        try {
            PerformanceRating nr = PerformanceRating.valueOf(sc.nextLine().trim().toUpperCase());
            emp.setRating(nr);
            System.out.println("✓ Rating updated for " + emp.getName() + " → " + nr + "\n");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid rating.\n");
        }
    }

    // ─────────────────────────────────────────────
    //  Option 6 – Apply leave
    // ─────────────────────────────────────────────
    private static void applyLeave() {
        System.out.print("Employee ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Employee emp = findEmployee(id);
        if (emp == null) { System.out.println("Employee not found.\n"); return; }

        System.out.printf("Leave balance for %s: %d paid days remaining%n",
                emp.getName(),
                emp.getLeaveRecord().getTotalEntitlement() - emp.getLeaveRecord().getPaidLeaveUsed());
        System.out.print("Days to apply: ");
        try {
            int days = Integer.parseInt(sc.nextLine().trim());
            // Instead of directly applying, add to pending queue
            pendingLeaveRequests.put(emp.getId(), days);
            System.out.println("✓ Leave request of " + days + " day(s) submitted for approval.\n");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.\n");
        }
    }

    // ─────────────────────────────────────────────
    //  Option 8 – Export CSV (HR_ADMIN)
    // ─────────────────────────────────────────────
    private static void exportPayroll() {
        try {
            AccessGuard.checkPermission(UserRole.HR_ADMIN);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.println("1. Export all employees\n2. Export single payslip");
        System.out.print("Choice: ");
        String c = sc.nextLine().trim();
        try {
            if ("2".equals(c)) {
                System.out.print("Employee ID: ");
                String id = sc.nextLine().trim().toUpperCase();
                Employee emp = findEmployee(id);
                if (emp == null) { System.out.println("Not found.\n"); return; }
                String file = exporter.exportPayslip(emp);
                System.out.println("✓ Payslip exported: " + file + "\n");
            } else {
                String file = exporter.exportAll(employees);
                System.out.println("✓ Payroll exported: " + file + "\n");
            }
        } catch (IOException e) {
            System.out.println("✗ Export failed: " + e.getMessage() + "\n");
        }
    }

    // ─────────────────────────────────────────────
    //  Option 9 – Tax demo
    // ─────────────────────────────────────────────
    private static void taxDemo() {
        System.out.println("=== Tax Calculator (Indian IT Slabs FY 2025-26) ===");
        double[] samples = {200000, 400000, 700000, 1200000, 2000000};
        System.out.printf("%-18s %-18s %-18s%n", "Annual Gross (₹)", "Annual Tax (₹)", "Monthly Tax (₹)");
        System.out.println("---------------------------------------------------");
        for (double s : samples) {
            double monthly = com.payrollsys.services.TaxCalculator.computeTax(s);
            System.out.printf("%,18.0f %,18.2f %,18.2f%n", s, monthly * 12, monthly);
        }
        System.out.println();
    }

    // ═════════════════════════════════════════════
    //  MANAGER-ONLY FEATURES (Options 10–13)
    // ═════════════════════════════════════════════

    // ─────────────────────────────────────────────
    //  Option 10 – Team Salary Summary [MANAGER]
    //  Shows department-wise: headcount, total gross,
    //  average gross, highest and lowest earner.
    // ─────────────────────────────────────────────
    private static void teamSalarySummary() {
        try {
            AccessGuard.checkPermission(UserRole.MANAGER);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.println("=== TEAM SALARY SUMMARY (Department-wise) ===\n");

        // Group employees by department
        Map<Department, List<Employee>> byDept = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment));

        System.out.printf("%-15s %-10s %-18s %-18s %-20s %-20s%n",
                "Department", "Headcount", "Total Gross (₹)", "Avg Gross (₹)",
                "Highest Earner", "Lowest Earner");
        System.out.println("─".repeat(105));

        double companyTotal = 0;
        for (Department dept : Department.values()) {
            List<Employee> team = byDept.getOrDefault(dept, Collections.emptyList());
            if (team.isEmpty()) continue;

            double total   = team.stream().mapToDouble(Employee::calculateSalary).sum();
            double avg     = total / team.size();
            Employee high  = team.stream().max(Comparator.comparingDouble(Employee::calculateSalary)).get();
            Employee low   = team.stream().min(Comparator.comparingDouble(Employee::calculateSalary)).get();
            companyTotal  += total;

            System.out.printf("%-15s %-10d %,18.2f %,18.2f %-20s %-20s%n",
                    dept, team.size(), total, avg,
                    high.getName() + " (" + String.format("%,.0f", high.calculateSalary()) + ")",
                    low.getName()  + " (" + String.format("%,.0f", low.calculateSalary())  + ")");
        }

        System.out.println("─".repeat(105));
        System.out.printf("%-15s %-10d %,18.2f%n", "TOTAL", employees.size(), companyTotal);
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Option 11 – Approve / Reject Leave [MANAGER]
    //  Processes entries from the pendingLeaveRequests
    //  queue one by one.
    // ─────────────────────────────────────────────
    private static void approveRejectLeave() {
        try {
            AccessGuard.checkPermission(UserRole.MANAGER);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        if (pendingLeaveRequests.isEmpty()) {
            System.out.println("✓ No pending leave requests.\n");
            return;
        }

        System.out.println("=== PENDING LEAVE REQUESTS ===\n");
        System.out.printf("%-10s %-20s %-10s %-15s %-12s%n",
                "Emp ID", "Name", "Dept", "Days Requested", "Balance Left");
        System.out.println("─".repeat(75));

        for (Map.Entry<String, Integer> entry : pendingLeaveRequests.entrySet()) {
            Employee emp = findEmployee(entry.getKey());
            if (emp == null) continue;
            int balance = emp.getLeaveRecord().getTotalEntitlement()
                        - emp.getLeaveRecord().getPaidLeaveUsed();
            System.out.printf("%-10s %-20s %-10s %-15d %-12d%n",
                    emp.getId(), emp.getName(), emp.getDepartment(),
                    entry.getValue(), balance);
        }
        System.out.println();

        System.out.print("Enter Employee ID to process (or DONE to exit): ");
        String input = sc.nextLine().trim().toUpperCase();

        while (!input.equals("DONE")) {
            if (!pendingLeaveRequests.containsKey(input)) {
                System.out.println("No pending request for that ID.");
            } else {
                Employee emp  = findEmployee(input);
                int days      = pendingLeaveRequests.get(input);
                System.out.printf("Action for %s – %d day(s) leave request [A=Approve / R=Reject]: ",
                        emp.getName(), days);
                String action = sc.nextLine().trim().toUpperCase();

                if ("A".equals(action)) {
                    try {
                        emp.getLeaveRecord().applyLeave(days);
                        pendingLeaveRequests.remove(input);
                        System.out.println("✓ Leave approved for " + emp.getName() + " (" + days + " days).\n");
                    } catch (LeaveException e) {
                        System.out.println("⚠ Insufficient balance: " + e.getMessage());
                        System.out.println("  Partially approve or reject manually.\n");
                    }
                } else if ("R".equals(action)) {
                    pendingLeaveRequests.remove(input);
                    System.out.println("✗ Leave rejected for " + emp.getName() + ".\n");
                } else {
                    System.out.println("Invalid action. Request left as pending.\n");
                }
            }
            System.out.print("Enter Employee ID to process (or DONE to exit): ");
            input = sc.nextLine().trim().toUpperCase();
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Option 12 – Performance Overview [MANAGER]
    //  Shows a rating distribution table with counts,
    //  percentages, and a simple ASCII bar chart.
    // ─────────────────────────────────────────────
    private static void performanceOverview() {
        try {
            AccessGuard.checkPermission(UserRole.MANAGER);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.println("=== PERFORMANCE OVERVIEW ===\n");

        Map<PerformanceRating, List<Employee>> byRating = employees.stream()
                .collect(Collectors.groupingBy(Employee::getRating));

        int total = employees.size();
        System.out.printf("%-15s %-8s %-8s  %s%n", "Rating", "Count", "Share", "Distribution");
        System.out.println("─".repeat(60));

        for (PerformanceRating rating : PerformanceRating.values()) {
            List<Employee> group = byRating.getOrDefault(rating, Collections.emptyList());
            int count   = group.size();
            double pct  = total == 0 ? 0 : (count * 100.0 / total);
            int bars    = (int) Math.round(pct / 5);   // 1 bar per 5%
            String bar  = "█".repeat(bars);

            System.out.printf("%-15s %-8d %5.1f%%  %s%n", rating, count, pct, bar);

            // List employee names under each rating
            group.forEach(e -> System.out.printf("               └─ %s (%s)%n",
                    e.getName(), e.getDepartment()));
        }
        System.out.println();

        // Highlight top performers
        System.out.println("── Top Performers (EXCELLENT) ──");
        employees.stream()
                .filter(e -> e.getRating() == PerformanceRating.EXCELLENT)
                .forEach(e -> System.out.printf("  ★ %-20s [%s | %s]%n",
                        e.getName(), e.getDepartment(), e.getGrade()));
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  Option 13 – Promote Employee [MANAGER]
    //  Upgrades an employee's grade by one level and
    //  applies a configurable salary hike percentage.
    // ─────────────────────────────────────────────
    private static void promoteEmployee() {
        try {
            AccessGuard.checkPermission(UserRole.MANAGER);
        } catch (UnauthorizedAccessException e) {
            System.out.println("✗ " + e.getMessage() + "\n"); return;
        }

        System.out.println("=== PROMOTE EMPLOYEE ===\n");
        System.out.print("Employee ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Employee emp = findEmployee(id);
        if (emp == null) { System.out.println("Employee not found.\n"); return; }

        Grade[] grades   = Grade.values();
        int currentIndex = Arrays.asList(grades).indexOf(emp.getGrade());

        if (currentIndex == grades.length - 1) {
            System.out.println("⚠ " + emp.getName() + " is already at the highest grade (" +
                    emp.getGrade() + "). Cannot promote further.\n");
            return;
        }

        Grade newGrade = grades[currentIndex + 1];

        System.out.printf("Employee   : %s%n", emp.getName());
        System.out.printf("Department : %s%n", emp.getDepartment());
        System.out.printf("Current    : Grade %s | Salary ₹%,.2f%n",
                emp.getGrade(), emp.getBaseSalary());
        System.out.printf("Proposed   : Grade %s%n", newGrade);

        System.out.print("Salary hike %% (e.g. 10 for 10%%): ");
        double hikePercent;
        try {
            hikePercent = Double.parseDouble(sc.nextLine().trim());
            if (hikePercent < 0 || hikePercent > 100)
                throw new NumberFormatException("Out of range");
        } catch (NumberFormatException e) {
            System.out.println("Invalid percentage.\n"); return;
        }

        System.out.printf("%nConfirm promotion of %s → Grade %s with %.1f%% hike? [Y/N]: ",
                emp.getName(), newGrade, hikePercent);
        String confirm = sc.nextLine().trim().toUpperCase();

        if ("Y".equals(confirm)) {
            double newSalary = emp.getBaseSalary() * (1 + hikePercent / 100.0);
            try {
                emp.setGrade(newGrade);
                emp.setBaseSalary(newSalary);
                System.out.printf("%n✓ %s promoted to Grade %s.%n", emp.getName(), newGrade);
                System.out.printf("  New Base Salary: ₹%,.2f  (hike: ₹%,.2f)%n%n",
                        newSalary, newSalary - emp.getBaseSalary() / (1 + hikePercent / 100.0) * (hikePercent / 100.0));
            } catch (Exception e) {
                System.out.println("✗ Promotion failed: " + e.getMessage() + "\n");
            }
        } else {
            System.out.println("Promotion cancelled.\n");
        }
    }

    // ─────────────────────────────────────────────
    //  Helper
    // ─────────────────────────────────────────────
    private static Employee findEmployee(String id) {
        return employees.stream()
                .filter(e -> e.getId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
    }
}