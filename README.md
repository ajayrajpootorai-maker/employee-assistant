# AI-Powered Employee Assistant

A console application built with **LangChain4j** that lets employees ask
natural-language questions. The assistant understands each request and invokes
the appropriate Java method (AI Tool) to answer it.

## Features

- `@AiService`-style declarative interface (`EmployeeAssistant`) with system
  instructions, implemented at runtime by LangChain4j `AiServices`
- AI Tools for:
  - retrieving employee details by employee ID
  - listing all employees
  - calculating annual salary from monthly salary
  - checking leave balance
  - recording leave usage and returning the remaining balance
- Conversation history via `ChatMemory` (`MessageWindowChatMemory`), so
  follow-up questions like "what is *her* annual salary?" work
- Interactive natural-language console chat

## Project layout

```
src/main/java/com/example/assistant/
├── EmployeeAssistant.java        AI-service interface (@SystemMessage)
├── EmployeeAssistantApp.java     Entry point: model, memory, tools, chat loop
├── model/Employee.java           Employee record
├── service/EmployeeService.java  In-memory employee store + leave accounting
└── tools/EmployeeTools.java      @Tool methods the LLM can invoke
```

## Configuration

The app uses an Anthropic-compatible chat model. It reads configuration from
environment variables (first non-blank wins):

| Setting   | Env vars tried (in order)                                              |
|-----------|------------------------------------------------------------------------|
| API key   | `TEKSTAC_CLAUDE_KEY`, `CLAUDE_API_KEY`, `ANTHROPIC_API_KEY`              |
| Base URL  | `TEKSTAC_CLAUDE_BASE_URL`, `LLM_BASE_URL`, `ANTHROPIC_BASE_URL`          |
| Model     | `CLAUDE_MODEL`, `ANTHROPIC_MODEL`, else first of `TEKSTAC_CLAUDE_MODELS` |

To use api.anthropic.com directly, just set `ANTHROPIC_API_KEY` and
`CLAUDE_MODEL` (e.g. `claude-haiku-4-5`).

## Run

```bash
mvn compile exec:java
```

Then chat:

```
You: What are the details of employee 101?
Assistant: Alice Johnson — Software Engineer in Engineering ...

You: What is her annual salary?
Assistant: Alice Johnson's annual salary is 90,000.00.

You: Employee 102 used 3 days of leave, what is the balance now?
Assistant: Recorded 3 leave day(s) for Bob Smith ... Remaining leave balance: 11 day(s)
```

Type `exit` or `quit` to stop.
