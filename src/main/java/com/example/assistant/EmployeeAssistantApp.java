package com.example.assistant;

import com.example.assistant.service.EmployeeService;
import com.example.assistant.tools.EmployeeTools;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.service.AiServices;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class EmployeeAssistantApp {

    private static final String DEFAULT_MODEL = "global.anthropic.claude-haiku-5-5";

    public static void main(String[] args) {
        String apiKey = firstEnv("TEKSTAC_CLAUDE_KEY", "CLAUDE_API_KEY", "ANTHROPIC_API_KEY");
        if (apiKey == null) {
            System.err.println("No API key found. Set ANTHROPIC_API_KEY (or TEKSTAC_CLAUDE_KEY) and retry.");
            System.exit(1);
        }

        String baseUrl = normalizeBaseUrl(
                firstEnv("TEKSTAC_CLAUDE_BASE_URL", "LLM_BASE_URL", "ANTHROPIC_BASE_URL"));
        String modelName = firstEnv("CLAUDE_MODEL", "ANTHROPIC_MODEL");
        if (modelName == null) {
            modelName = firstModelFromEnvOrDefault();
        }

        AnthropicChatModel model = AnthropicChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .build();

        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(20);

        EmployeeAssistant assistant = AiServices.builder(EmployeeAssistant.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .tools(new EmployeeTools(new EmployeeService()))
                .build();

        System.out.println("==============================================");
        System.out.println("   AI-Powered Employee Assistant (LangChain4j)");
        System.out.println("==============================================");
        System.out.println("Ask me anything about employees. Examples:");
        System.out.println("  - What are the details of employee 101?");
        System.out.println("  - What is the annual salary of employee 103?");
        System.out.println("  - How much leave does employee 104 have left?");
        System.out.println("  - Employee 102 used 3 days of leave, what's the balance now?");
        System.out.println("Type 'exit' or 'quit' to stop.\n");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            while (true) {
                System.out.print("You: ");
                String input = reader.readLine();
                if (input == null || input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                    break;
                }
                if (input.isBlank()) {
                    continue;
                }
                try {
                    System.out.println("Assistant: " + assistant.chat(input) + "\n");
                } catch (Exception e) {
                    System.out.println("Assistant: Sorry, something went wrong: " + e.getMessage() + "\n");
                }
            }
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            System.exit(1);
        }
        System.out.println("Goodbye!");
    }

    private static String firstEnv(String... names) {
        for (String name : names) {
            String value = System.getenv(name);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            return null;
        }
        String url = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        // LangChain4j appends "messages" to the base URL, so the API version
        // segment must be part of it.
        return url.endsWith("/v1") ? url + "/" : url + "/v1/";
    }

    private static String firstModelFromEnvOrDefault() {
        String models = System.getenv("TEKSTAC_CLAUDE_MODELS");
        if (models != null && !models.isBlank()) {
            return models.split(",")[0].trim();
        }
        return DEFAULT_MODEL;
    }
}
