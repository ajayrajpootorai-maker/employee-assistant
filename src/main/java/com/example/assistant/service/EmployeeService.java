package com.example.assistant.service;

import com.example.assistant.model.Employee;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory employee store. In a real application this would be
 * backed by a database or an HR system.
 */
public class EmployeeService {

    private final Map<Integer, Employee> employees = new ConcurrentHashMap<>();

    public EmployeeService() {
        add(new Employee(101, "Alice Johnson", "Engineering", "Software Engineer",
                "alice.johnson@example.com", 7500.0, 24, 6));
        add(new Employee(102, "Bob Smith", "Human Resources", "HR Manager",
                "bob.smith@example.com", 8200.0, 24, 10));
        add(new Employee(103, "Carol Williams", "Finance", "Financial Analyst",
                "carol.williams@example.com", 6800.0, 20, 4));
        add(new Employee(104, "David Brown", "Engineering", "DevOps Engineer",
                "david.brown@example.com", 7200.0, 24, 12));
        add(new Employee(105, "Emma Davis", "Marketing", "Marketing Specialist",
                "emma.davis@example.com", 5900.0, 18, 3));
    }

    public void add(Employee employee) {
        employees.put(employee.id(), employee);
    }

    public Optional<Employee> findById(int id) {
        return Optional.ofNullable(employees.get(id));
    }

    public List<Employee> findAll() {
        return List.copyOf(employees.values());
    }

    /**
     * Records {@code days} of used leave for the employee and returns the
     * updated record, or throws if the employee does not exist or does not
     * have enough remaining leave.
     */
    public Employee recordLeaveUsage(int id, int days) {
        Employee employee = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No employee found with ID " + id));
        if (days <= 0) {
            throw new IllegalArgumentException("Leave days used must be a positive number");
        }
        if (days > employee.remainingLeaveDays()) {
            throw new IllegalStateException(
                    "Employee " + id + " only has " + employee.remainingLeaveDays()
                            + " leave day(s) remaining, cannot use " + days);
        }
        Employee updated = employee.withUsedLeaveDays(employee.usedLeaveDays() + days);
        employees.put(id, updated);
        return updated;
    }
}
