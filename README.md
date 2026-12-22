# 💼 PayrollSys: Employee Payroll Management System

A console-based payroll management system in **Java**, built around core **Object-Oriented Programming** principles. It handles salary calculation for different employee types, Indian income-tax slabs, PF/ESI deductions, attendance-based proration, leave management and role-based access. A **web dashboard prototype** comes with it.

> Object Oriented Programming through Java project, MBA Tech (Computer Engineering), Semester IV, SVKM's NMIMS Mukesh Patel School of Technology Management & Engineering, Mumbai (AY 2025–26)

![Web dashboard prototype](docs/screenshots/dashboard.png)

---

## ✨ Features

| # | Feature | Implemented with |
|---|---|---|
| 1 | Leave & deduction management | `LeaveRecord`, `LeaveException` |
| 2 | Tax calculation engine (Indian IT slabs) | `TaxCalculator` |
| 3 | Provident Fund & benefits (PF 12%, ESI 0.75%) | `Benefits` |
| 4 | Department & grade system | Enums with salary multipliers |
| 5 | Attendance-linked pay proration | `AttendanceRecord`, `DayStatus` |
| 6 | Payroll history & reports | `HashMap<Month, List<Employee>>` |
| 7 | Performance bonus system | `PerformanceRating` enum with bonus % |
| 8 | CSV export | `ExportService` (timestamped files) |
| 9 | Search / filter / sort | `DashboardService`, `Comparator` chains |
| 10 | Login & role-based access | `UserSession` (Singleton), `AccessGuard` |

Data persists between runs through Java serialization (`DataStore`).

---

## 🧱 OOP concepts used

| Concept | Where |
|---|---|
| **Abstraction** | `Employee` is an abstract class with an abstract `calculateSalary()` |
| **Inheritance** | `FullTimeEmployee`, `PartTimeEmployee` and `ContractEmployee` extend `Employee` |
| **Polymorphism** | Each subclass overrides `calculateSalary()` with its own pay logic |
| **Interfaces** | `IPayable` defines gross, deductions and net salary; `Comparable<Employee>` handles sorting |
| **Encapsulation** | Private fields with getters/setters across the model classes |
| **Enums with behaviour** | `Grade` (L1–L5 multipliers), `PerformanceRating` (bonus %), `UserRole`, `Department` |
| **Custom exceptions** | `InvalidSalaryException`, `LeaveException`, `UnauthorizedAccessException` |
| **Design pattern** | Singleton (`UserSession`) |
| **Collections** | `ArrayList`, `HashMap`, `Comparator` chains |
| **File I/O** | Serialization (`DataStore`), CSV export (`ExportService`) |

---

## 📁 Project structure

```
src/
├── Main.java                  # Entry point, login and interactive menu
└── com/payrollsys/
    ├── auth/                  # UserSession (Singleton), AccessGuard
    ├── enums/                 # Department, Grade, PerformanceRating, DayStatus, UserRole
    ├── exceptions/            # Custom checked exceptions
    ├── interfaces/            # IPayable
    ├── model/                 # Employee (abstract) + 3 subclasses, Benefits, AttendanceRecord, LeaveRecord
    ├── persistence/           # DataStore (serialization)
    └── services/              # TaxCalculator, PayrollHistory, DashboardService, ExportService
docs/
└── index.html                 # Web dashboard prototype
```

---

## ▶️ How to run

Requires **JDK 17+**.

```bash
# Compile
mkdir -p out
javac -d out -sourcepath src $(find src -name "*.java")

# Run
java -cp out Main
```

On Windows (PowerShell):
```powershell
mkdir out
javac -d out -sourcepath src (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

### Demo accounts

| Username | Role | Access |
|---|---|---|
| `admin` | HR_ADMIN | Full access: add employees, update performance, export CSV |
| `manager` | MANAGER | Team summaries, leave approvals, promotions |
| `emp` | EMPLOYEE | Own payslip and leave |

### Sample payslip (console)

```
=========================================
          PAYROLLSYS - PAYSLIP
=========================================
Employee ID   : E001
Name          : Arjun Mehta
Department    : ENGINEERING
Grade         : L4
Rating        : GOOD
Type          : FullTimeEmployee
-----------------------------------------
EARNINGS
  Base Salary           :    60,000.00
  Gross (calculated)    :    97,476.92
-----------------------------------------
DEDUCTIONS
  PF (12% of Basic)     :     7,200.00
  ESI (0.75%)           :       731.08
  Health Insurance      :     1,500.00
  Income Tax (Monthly)  :    14,162.80
  Total Deductions      :    23,593.88
-----------------------------------------
NET TAKE-HOME PAY       :    73,883.05
=========================================
```

---

## 🖥️ Web dashboard (UI prototype)

`docs/index.html` is a standalone front-end prototype showing what a GUI for PayrollSys could look like: an employee list with filters and sorting, a payslip view, payroll history, a deductions overview, a leave ledger and CSV export.

> **Note:** the dashboard is a separate HTML/CSS/JavaScript prototype with its own sample data. It is **not connected** to the Java backend, so some figures (such as the tax amounts, the exceptions counter and leave days) are illustrative and differ from the console app.

![Deductions view](docs/screenshots/deductions.png)

---

## 👥 Team

- Maanya Oberoi
- Aiyana Agrawal
- Manvi Segan

Faculty: Anuja Narvekar
