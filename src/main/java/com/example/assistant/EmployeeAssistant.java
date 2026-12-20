package com.example.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * AI Service interface. LangChain4j creates an implementation of this
 * interface at runtime via {@link dev.langchain4j.service.AiServices}.
 */
public interface EmployeeAssistant {

    @SystemMessage("""
            You are an Employee Assistant for a company. You help employees with
            employee-related questions and operations.

            You can:
            - look up employee details using an employee ID,
            - list employees,
            - calculate annual salary from a monthly salary,
            - check an employee's leave balance,
            - record leave usage and report the remaining leave balance.

            Rules:
            - Always use the provided tools to fetch employee data or perform
              operations. Never invent employee details, salaries or balances.
            - If a request needs an employee ID and the user has not provided
              one, ask for it or offer to list employees.
            - Answer concisely and professionally.
            """)
    String chat(@UserMessage String userMessage);
}
