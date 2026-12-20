package com.example.assistant.tools;

import com.example.assistant.model.Employee;
import com.example.assistant.service.EmployeeService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * AI Tools the assistant can invoke to answer employee-related questions.
 */
public class EmployeeTools {

    private final EmployeeService employeeService;

    public EmployeeTools(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Tool("Retrieve the details of an employee using their employee ID, "
            + "including name, department, designation, email and monthly salary")
    public String getEmployeeDetails(@P("the employee ID") int employeeId) {
        return employeeService.findById(employeeId)
                .map(e -> """
                        Employee ID: %d
                        Name: %s
                        Department: %s
                        Designation: %s
                        Email: %s
                        Monthly salary: %.2f""".formatted(
                        e.id(), e.name(), e.department(), e.designation(),
                        e.email(), e.monthlySalary()))
                .orElse("No employee found with ID " + employeeId);
    }

    @Tool("List all employees with their ID, name and department. "
            + "Use this when the user asks about employees without giving an ID")
    public String listEmployees() {
        return employeeService.findAll().stream()
                .sorted(Comparator.comparingInt(Employee::id))
                .map(e -> "%d - %s (%s, %s)".formatted(e.id(), e.name(), e.designation(), e.department()))
                .collect(Collectors.joining("\n"));
    }

    @Tool("Calculate the annual salary of an employee based on their monthly salary")
    public String calculateAnnualSalary(@P("the monthly salary amount") double monthlySalary) {
        return "Annual salary: %.2f (%.2f per month x 12)".formatted(monthlySalary * 12, monthlySalary);
    }

    @Tool("Check the leave balance of an employee using their employee ID. "
            + "Returns total leave days, used leave days and remaining leave days")
    public String checkLeaveBalance(@P("the employee ID") int employeeId) {
        return employeeService.findById(employeeId)
                .map(e -> """
                        Employee: %s (ID %d)
                        Total leave days: %d
                        Used leave days: %d
                        Remaining leave days: %d""".formatted(
                        e.name(), e.id(), e.totalLeaveDays(), e.usedLeaveDays(), e.remainingLeaveDays()))
                .orElse("No employee found with ID " + employeeId);
    }

    @Tool("Record that an employee has used a number of leave days and return their "
            + "remaining leave balance. Use this when an employee takes or uses leave")
    public String recordLeaveUsage(@P("the employee ID") int employeeId,
                                   @P("the number of leave days used") int daysUsed) {
        try {
            Employee e = employeeService.recordLeaveUsage(employeeId, daysUsed);
            return """
                    Recorded %d leave day(s) for %s (ID %d).
                    Used leave days: %d of %d
                    Remaining leave balance: %d day(s)""".formatted(
                    daysUsed, e.name(), e.id(), e.usedLeaveDays(), e.totalLeaveDays(), e.remainingLeaveDays());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return "Could not record leave: " + ex.getMessage();
        }
    }
}
