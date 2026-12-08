# Shop Data RAG Agent

Ask questions about an online shop's data in plain language and get answers backed by real queries.

The assistant uses Claude to turn a question into SQL, runs the SQL on a local SQLite database of about 100k real orders and reviews, and answers from the results. Every answer shows the queries it ran and the rows it got back, so you can check it.

> **Q:** How does late delivery affect review scores?
>
> **A:** Late delivery hurts review scores a lot. On-time orders average **4.29 stars**, while late orders average **2.27**. Even 1–3 days late lowers the average by about 1 star. Late orders are only about 7% of deliveries, but they account for about 37% of 1-star reviews.
>
> *2 SQL queries · 16 s*

## Features

- **Plain-language questions** over a relational database (7 tables, about 500k rows)
- **An agent loop written by hand** with the official Anthropic Java SDK: Claude decides which queries to run, reads the results, and runs more if it needs them
- **Self-correction:** when a query fails, Claude gets the error message and fixes the query
- **Answers you can check:** the UI shows every SQL query with its result table
- **Safe by design:** model-written SQL can't change the data (see [Safety](#safety))
- **Prompt caching:** the schema and instructions are cached between calls, so repeat requests cost less
- **Cost display:** time and tokens are shown for each answer

## How it works

```mermaid
sequenceDiagram
    participant U as User (browser)
    participant A as Spring Boot app
    participant C as Claude
    participant D as SQLite (read-only)

    U->>A: question
    A->>C: question + schema + run_sql tool
    loop until Claude has the answer
        C->>A: run_sql(SELECT ...)
        A->>D: run query (read-only, row limit, timeout)
        D-->>A: rows, or an error
        A->>C: result as JSON
    end
    C-->>A: final answer
    A-->>U: answer + the SQL and results used
```

1. **Schema in the prompt.** At startup the app reads each table's `CREATE` statement from SQLite, including column comments such as `-- in BRL` or `-- 1 to 5`, and adds row counts. Together with instructions about the data (dates, currency, how to count unique customers, reviews in Portuguese), this forms the system prompt. It doesn't change, so it's cached.
2. **One tool: `run_sql`.** Claude can only see the data through this tool. The tool uses strict JSON schema validation.
3. **The loop** (`ChatService.kt`): send the question, run every `run_sql` call Claude makes, return the results (or the error), and repeat until Claude answers. A limit on tool calls per question stops runaway loops.
4. **Conversation:** the browser sends earlier questions and answers back, so follow-up questions work.

### Why text-to-SQL and not only vector search?

Most of this data is structured: prices, dates, scores, states. Questions like "top categories by sales in 2017" need exact aggregation, which SQL does well and vector search can't do. Review texts are the exception, since they need search by meaning. That's the next step (see [Roadmap](#roadmap)): Claude will get a second tool, `search_reviews`, and choose which tool fits each question.

## Safety

The model writes the SQL, so the app treats it as untrusted input. There are three layers:

| Layer | What it stops |
|---|---|
| The SQLite connection is opened **read-only** | Any write, even one hidden inside a `WITH` query |
| Only **one** `SELECT` / `WITH` statement is accepted | Chained statements like `SELECT 1; DROP TABLE ...` |
| **Row limit** (200) and **query timeout** (10 s) | Huge results and slow queries |

`SqlRunnerTest.kt` covers these cases.

## Data

The data is the [Olist Brazilian E-Commerce dataset](https://www.kaggle.com/datasets/olistbr/brazilian-ecommerce): real, anonymized orders from a Brazilian marketplace, September 2016 to October 2018.

| Table | Rows | Contents |
|---|---|---|
| `orders` | 99,441 | status and timestamps: purchased, approved, shipped, delivered, estimated |
| `order_items` | 112,650 | product, seller, price and freight for each item |
| `customers` | 99,441 | city and state (`customer_unique_id` identifies the person) |
| `products` | 32,951 | category (English and Portuguese), size and weight |
| `sellers` | 3,095 | city and state |
| `payments` | 103,886 | payment type, installments, value |
| `reviews` | 99,224 | score from 1 to 5, plus a title and message in Portuguese (40,968 have text) |

`scripts/build_db.sql` turns the raw CSVs into a clean database. It renames columns to clear names (and fixes typos like `lenght`), sets real types, turns empty strings into `NULL`, translates product categories to English, and adds indexes. The map coordinates table (1M rows) is left out because it doesn't help answer questions.

## Tech stack

- **Kotlin 2** and **Spring Boot 4** (Java 21)
- **Anthropic Java SDK**, using **Claude Opus 5.5** with tool use, prompt caching and server-side refusal fallback
- **SQLite** through `sqlite-jdbc`
- A plain HTML/JS chat page, with no frontend build step
- **JUnit 5** for tests

## Getting started

**Requirements:** Java 21+, Maven, `sqlite3`, and a [Claude API key](https://console.anthropic.com).

```bash
# 1. Get the data: download the zip from Kaggle (free account needed)
#    https://www.kaggle.com/datasets/olistbr/brazilian-ecommerce
unzip archive.zip -d data/raw

# 2. Build the database (takes a few seconds)
scripts/build_db.sh

# 3. Run
export ANTHROPIC_API_KEY=your-key
mvn spring-boot:run
```

Open http://localhost:8080.

Run the tests with `mvn test`.

### Configuration

`src/main/resources/application.yml`:

| Setting | Default | Meaning |
|---|---|---|
| `shop-assistant.model` | `claude-opus-5-5` | Claude model |
| `shop-assistant.max-rows` | `200` | rows returned to Claude per query |
| `shop-assistant.query-timeout-seconds` | `10` | query timeout |
| `shop-assistant.max-tool-calls` | `8` | maximum queries per question |

### API

```bash
curl -X POST localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{"question": "Which states have the most customers?"}'
```

The response contains `answer`, `steps` (each SQL query with its columns and rows, or an error), and the token counts and time.

## Project structure

```
scripts/
  build_db.sh, build_db.sql     CSV files → data/olist.db
src/main/kotlin/com/shopassistant/
  chat/ChatService.kt           agent loop: Claude ↔ run_sql
  chat/Prompts.kt               system prompt
  db/SqlRunner.kt               read-only query runner with limits
  db/SchemaService.kt           schema description for the prompt
  web/ChatController.kt         POST /api/chat
src/main/resources/static/
  index.html                    chat page
src/test/kotlin/…/SqlRunnerTest.kt
```

## Roadmap

See [plan.md](plan.md) for details.

- [x] Clean SQLite database from the Olist CSV files
- [x] Web chat: question → SQL → answer, with self-correction and safety checks
- [ ] **Search reviews by meaning**: embeddings stored in SQLite (sqlite-vec) and a `search_reviews` tool, so Claude can combine SQL with semantic search
- [ ] **Accuracy evaluation**: a set of test questions with known answers, with results for different setups
- [ ] **MCP server**: the same tools available to Claude Desktop and Claude Code
- [ ] Streaming answers, Docker setup, demo GIF

## License

The code is released under the MIT license. The Olist dataset is licensed separately under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) and isn't included in this repository.

## Visual representation
<img width="568" height="732" alt="image" src="https://github.com/user-attachments/assets/1c2660d5-db92-4c56-aecf-8716fb1cd562" />

