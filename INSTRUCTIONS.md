# Employee Assistant — Requirements & Run Instructions

## Project Requirements

An AI-powered Employee Assistant built with **LangChain4j** that understands
natural-language requests and invokes Java methods through AI Tools.

1. `EmployeeAssistant` interface created as an AI Service (implemented at
   runtime by `AiServices`).
2. System instructions defined via `@SystemMessage` — the assistant must use
   tools for all employee data and never invent details.
3. Tool to retrieve employee details by employee ID —
   `EmployeeTools.getEmployeeDetails(int)`.
4. Tool to calculate annual salary from monthly salary —
   `EmployeeTools.calculateAnnualSalary(double)` (monthly × 12).
5. Tool to check employee leave balance —
   `EmployeeTools.checkLeaveBalance(int)` (total / used / remaining days).
6. Tool to calculate remaining leave after usage —
   `EmployeeTools.recordLeaveUsage(int, int)` validates and deducts days,
   then returns the new balance.
7. Conversation history maintained with `ChatMemory`
   (`MessageWindowChatMemory`, 20 messages).
8. Natural-language interaction through a console chat loop.

## Prerequisites

- **Java 21+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- An Anthropic-compatible API key — the app reads environment variables:

| Setting  | Env vars tried (in order)                                     |
|----------|---------------------------------------------------------------|
| API key  | `TEKSTAC_CLAUDE_KEY`, `CLAUDE_API_KEY`, `ANTHROPIC_API_KEY`     |
| Base URL | `TEKSTAC_CLAUDE_BASE_URL`, `LLM_BASE_URL`, `ANTHROPIC_BASE_URL` |
| Model    | `CLAUDE_MODEL`, `ANTHROPIC_MODEL`, else `TEKSTAC_CLAUDE_MODELS` |

For direct Anthropic API usage:

```bash
export ANTHROPIC_API_KEY=sk-ant-...
export CLAUDE_MODEL=claude-haiku-4-5
```

## How to Run

From the project root (`AI-Powered Employee/`):

```bash
# 1. Compile
mvn compile

# 2. Run the assistant
mvn exec:java
```

Or in one step:

```bash
mvn compile exec:java
```

## Using the Assistant

Once running, type questions at the `You:` prompt:

```
You: What are the details of employee 101?
You: What is her annual salary?                     # uses chat memory
You: How much leave does employee 104 have left?
You: Employee 102 used 3 days of leave, what is the balance now?
You: List all employees
```

Type `exit` or `quit` to stop.

## Sample Data

Five employees are seeded in `EmployeeService` (IDs **101–105**):

| ID  | Name           | Department  | Monthly Salary | Leave (used/total) |
|-----|----------------|-------------|----------------|--------------------|
| 101 | Alice Johnson  | Engineering | 7,500          | 6 / 24             |
| 102 | Bob Smith      | HR          | 8,200          | 10 / 24            |
| 103 | Carol Williams | Finance     | 6,800          | 4 / 20             |
| 104 | David Brown    | Engineering | 7,200          | 12 / 24            |
| 105 | Emma Davis     | Marketing   | 5,900          | 3 / 18             |

## Troubleshooting

- **`No API key found`** — set one of the API-key env vars above.
- **`{"detail":"Not Found"}`** — the base URL is missing the `/v1` API
  segment; the app auto-appends it, so check that `*_BASE_URL` points to the
  gateway root (e.g. `https://llmgw-wp.tekstac.com`).
- **Empty/old responses after editing code** — run `mvn compile` before
  `exec:java`; `mvn exec:java` alone does not recompile.
