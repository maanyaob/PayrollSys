package com.payrollsys.persistence;

import com.payrollsys.model.Employee;

import java.io.*;
import java.util.*;

public class DataStore {

    private static final String FILE = "payrollsys_data.ser";

    // Load data from file
    public static boolean load(List<Employee> employees,
                               Map<String, Integer> leaveRequests) {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE))) {

            employees.clear();
            leaveRequests.clear();

            employees.addAll((List<Employee>) ois.readObject());
            leaveRequests.putAll((Map<String, Integer>) ois.readObject());

            return true;

        } catch (Exception e) {
            return false; // file not found or first run
        }
    }

    // Save data to file
    public static void save(List<Employee> employees,
                            Map<String, Integer> leaveRequests) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE))) {

            oos.writeObject(employees);
            oos.writeObject(leaveRequests);

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
}