package com.example.assistant.model;

public record Employee(
        int id,
        String name,
        String department,
        String designation,
        String email,
        double monthlySalary,
        int totalLeaveDays,
        int usedLeaveDays) {

    public int remainingLeaveDays() {
        return totalLeaveDays - usedLeaveDays;
    }

    public Employee withUsedLeaveDays(int newUsedLeaveDays) {
        return new Employee(id, name, department, designation, email,
                monthlySalary, totalLeaveDays, newUsedLeaveDays);
    }
}
