# Shop Data RAG Agent

Ask questions about an online shop's data in plain language and get answers backed by real queries.

The assistant uses Claude with two tools: **SQL** for exact numbers, and **search by meaning** over customer reviews. It works on a local SQLite database of about 100k real orders and reviews. Every answer shows the queries and searches it ran and what came back, so you can check it.

<p align="center">
  <img src="docs/demo.gif" alt="Asking 'What do customers in Rio de Janeiro say about late deliveries?': tool steps appear live, then the answer with quoted reviews, and the SQL queries and review searches it ran" width="700">
</p>

## Features

- **Plain-language questions** over a relational database (7 tables, about 500k rows)
- **Hybrid review search across languages:** ask in English and find matching reviews written in Portuguese. It combines search by meaning (embeddings computed locally, no extra API) with keyword search (SQLite FTS5).
- **SQL and search combined:** Claude can limit a review search with SQL, e.g. "reviews of *late* orders from *Rio de Janeiro*"
- **An agent loop written by hand** with the official Anthropic Java SDK: Claude decides which tools to call, reads the results, and calls more if it needs them
- **Self-correction:** when a query fails, Claude gets the error message and fixes the query
- **Live progress:** answers stream to the page, and each tool step shows as soon as it runs, with a live summary of Claude's thinking
- **Answers you can check:** the UI shows every SQL query and review search with its results
- **Safe by design:** model-written SQL can't change the data (see [Safety](#safety))
- **Prompt caching:** the schema and instructions are cached between calls, so repeat requests cost less
- **Cost display:** time and tokens are shown for each answer
- **MCP server:** the same tools are available to any MCP client, such as Claude Code or Claude Desktop, over HTTP or stdio (see [MCP server](#mcp-server))

## Example

> **Q:** What do customers in Rio de Janeiro say about late deliveries?

Claude makes 3 tool calls:

1. `run_sql`: in RJ, **13.5%** of delivered orders arrive late. Late orders average **2.13 stars**, against **4.24** for on-time orders.
2. `search_reviews("delivery was very late, product did not arrive on time")` limited by `filter_sql` to reviews of late RJ orders
3. `search_reviews("no response from the store about my late order, want to cancel and get refund")` with the same filter

It then answers with the themes it found, quoting reviews with English translations. The themes are the long wait itself, reviews written before the item arrived, no reply from the store, refund requests, and customers who forgive the delay when the product is fine. It notes that the quotes are examples, not counts.

*Time: about 22 s. Tokens: about 7k input (5k cached) and 1.9k output.*

## How it works

```mermaid
sequenceDiagram
    participant U as User (browser)
    participant A as Spring Boot app
    participant C as Claude
    participant D as SQLite (read-only)
    participant V as Review vectors (in memory)

    U->>A: question
    A->>C: question + schema + tools
    loop until Claude has the answer
        alt exact numbers
            C->>A: run_sql(SELECT ...)
            A->>D: run query (read-only, row limit, timeout)
            D-->>A: rows, or an error
        else what customers say
            C->>A: search_reviews(query, filter_sql?)
            A->>D: optional filter → allowed review ids
            A->>V: embed query, find the closest reviews
            V-->>A: best matches
        end
        A->>C: result as JSON
    end
    C-->>A: final answer
    A-->>U: answer + every query and search used
```

1. **Schema in the prompt.** At startup the app reads each table's `CREATE` statement from SQLite, including column comments such as `-- in BRL` or `-- 1 to 5`, and adds row counts. Together with instructions about the data (dates, currency, how to count unique customers, reviews in Portuguese, when to use which tool), this forms the system prompt. It doesn't change, so it's cached.
2. **Two tools** (`Tools.kt`), both with strict JSON schema validation:
   - `run_sql(sql)`: one read-only `SELECT`. Use it for counts, sums, rankings and other exact facts.
   - `search_reviews(query, keywords?, filter_sql?, limit?)`: reviews that best match the query. With Portuguese `keywords` it's a hybrid search. `filter_sql` is a `SELECT` that returns `review_id`s, so the search only looks at those reviews.
3. **The loop** (`ChatService.kt`): send the question, run every tool call Claude makes, return the results (or the error), and repeat until Claude answers. A limit on tool calls per question stops runaway loops.
4. **Conversation:** the browser sends earlier questions and answers back, so follow-up questions work.

### Review search (the retrieval part)

- **Model:** [multilingual-e5-small](https://huggingface.co/intfloat/multilingual-e5-small) (384 dimensions), quantized to int8 and run in the JVM with ONNX Runtime and the Hugging Face tokenizer (`Embedder.kt`). It's multilingual, so English questions match Portuguese reviews. It runs locally, so review text never leaves the machine for indexing.
- **Indexing:** on first start, the app embeds the 42,120 reviews that have text (reviews with no real text, like "." or "****", are skipped). This takes about 3.5 minutes on a laptop. The vectors are stored in the `review_embeddings` table of the same `olist.db` file, so this happens only once.
- **Search:** at startup all vectors are loaded into one float array (about 65 MB). A search embeds the question and computes the cosine similarity with every review, which takes about 30 ms. At this size an exact search is fast enough, so an approximate index (HNSW, sqlite-vec, a vector database) would only add complexity.
- **Hybrid search:** Claude can also pass Portuguese keywords (e.g. `nota fiscal`, or `quebrad*` for any ending). They're searched in an SQLite **FTS5** index (BM25 ranking, accents ignored), built once from the same texts. The two rankings (top 100 each) are merged with **reciprocal rank fusion**: each review scores `1 / (60 + rank)` in each list and the scores are added. This needs no tuning and fixes rare topics where search by meaning alone drifts toward common complaints (see [Evaluation](#evaluation)).
- **Combining with SQL:** `filter_sql` runs through the same read-only SQL runner, and both searches then rank only the review ids it returns.

| English search | Top match (Portuguese) | Meaning |
|---|---|---|
| product arrived broken | "Produto veio quebrado" | The product came broken |
| delivery was very late | "Tive atraso na entrega" | My delivery was late |
| received a different product than I ordered | "Produto enviado diferente do solicitado" | A different product was sent than the one ordered |
| great quality, fast shipping | "Produto excelente e entrega super rápida" | Excellent product and super fast delivery |

### Why two tools and not only vector search?

Most of this data is structured: prices, dates, scores, states. Questions like "top categories by sales in 2017" need exact aggregation, which SQL does well and vector search can't do. Review texts are the exception: finding "complaints about broken items" needs search by meaning, because people use many different words for it. Claude chooses the tool for each part of the question, and `filter_sql` lets the two work together.

## MCP server

The tools are also served over the [Model Context Protocol](https://modelcontextprotocol.io), so any MCP client can query the shop data with its own model. The MCP tools call the same code as the web chat (`Tools.kt`), so the read-only SQL checks and the hybrid search are identical.

| Tool | What it does |
|---|---|
| `get_schema` | How to use the tools, notes on the data, and the database schema. Clients are told to call it first. |
| `run_sql` | One read-only `SELECT`, with rows returned as JSON |
| `search_reviews` | Hybrid review search (`query`, `keywords?`, `filter_sql?`, `limit?`) |

All three are marked read-only. Errors (e.g. a rejected `DELETE`) come back as MCP tool errors, so the client's model can fix its call.

**Claude Code (HTTP):** while the app is running, the server is at `http://localhost:8080/mcp` (streamable HTTP):

```bash
claude mcp add --transport http shop-data http://localhost:8080/mcp
```

**Claude Desktop (stdio):** build the jar once (`mvn -DskipTests package`), then add this to `~/Library/Application Support/Claude/claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "shop-data": {
      "command": "/absolute/path/to/shop-data-rag-agent/scripts/mcp-stdio.sh"
    }
  }
}
```

The stdio mode (`application-stdio.yml`) starts without the web server or an Anthropic API key, since the client's model does the reasoning. Logs go to `logs/mcp-stdio.log`, because stdout is reserved for MCP messages.

## Evaluation

The review search is measured by a free check that doesn't call Claude (`RetrievalEvalTest.kt`):

- **21 English test searches** (`eval/retrieval/cases.json`). Each has the Portuguese words a matching review would contain (e.g. *quebrado, danificado, rachado…* for "product arrived broken"), plus short Portuguese keywords like the ones Claude passes in hybrid mode.
- **Precision@10:** the share of the top 10 results that contain one of the relevance words.
- **Star agreement:** complaint searches should return mostly 1–2★ reviews, and praise searches 4–5★.

| Metric | Meaning only | Hybrid (meaning + keywords) |
|---|---|---|
| **Precision@10** | 59% | **89%** |
| Precision@5 | 64% | 93% |
| Star agreement@10 | 88% | 89% |
| Time per search | ~25 ms | ~25 ms |

**How it got here:**
1. **The first run found a data bug.** 260 reviews with no real text (".", "****", empty lines) had been embedded and filled the results for rare topics. They're now excluded.
2. **Search by meaning alone worked for common topics** (late delivery, refunds, quality: 80–100%) **but not for rare ones.** 376 reviews mention *"nota fiscal"* (invoice), yet only 1 reached the top 10 for "I did not receive the invoice". Results drifted toward the most common complaint, "I didn't receive my order".
3. **Hybrid search fixed this:** invoice went from 10% to 60%, sizes from 30% to 80%, packaging from 20% to 70%, and no search got worse.

**Caveat:** the relevance labels are keyword patterns, and the hybrid keywords overlap with them, which favors hybrid search in the headline number. That's why the report (`eval/retrieval/report.md`) lists the top 10 for both modes on every search, and the hybrid gains hold up when you read them: for example *"NÃO VEIO A NOTA FISCAL"* (*the invoice didn't come*), *"Faltou a nota fiscal"* (*the invoice was missing*). Star agreement, which doesn't depend on keywords, stayed the same.

```bash
mvn test -Dgroups=eval -Dsurefire.excludedGroups=   # about 10 seconds
```

## Safety

The model writes the SQL, so the app treats it as untrusted input. There are three layers:

| Layer | What it stops |
|---|---|
| The SQLite connection is opened **read-only** | Any write, even one hidden inside a `WITH` query |
| Only **one** `SELECT` / `WITH` statement is accepted | Chained statements like `SELECT 1; DROP TABLE ...` |
| **Row limit** (200, or 100k for search filters) and **query timeout** (10 s) | Huge results and slow queries |

The SQL connection also adds an `unaccent(text)` function (lowercase, accents removed), because SQLite's `lower()` only handles A–Z. With it, `unaccent(message) LIKE '%nao veio%'` also matches *"NÃO VEIO"*.

`SqlRunnerTest.kt` covers these cases. `filter_sql` goes through the same checks.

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
| `reviews` | 99,224 | score from 1 to 5, plus a title and message in Portuguese |
| `review_embeddings` | 42,120 | one vector per review with text (created by the app) |
| `reviews_fts` | 42,120 | keyword index of the same texts (created by the app) |

`scripts/build_db.sql` turns the raw CSVs into a clean database. It renames columns to clear names (and fixes typos like `lenght`), sets real types, turns empty strings into `NULL`, translates product categories to English, and adds indexes. The map coordinates table (1M rows) is left out because it doesn't help answer questions.

## Tech stack

- **Kotlin 2** and **Spring Boot 4** (Java 21)
- **Anthropic Java SDK**, using **Claude Opus 5.5** with tool use, prompt caching and server-side refusal fallback
- **SQLite** through `sqlite-jdbc`
- **ONNX Runtime** and **DJL Hugging Face tokenizers** for local embeddings (multilingual-e5-small)
- **SQLite FTS5** for keyword search
- **Spring AI MCP server** (streamable HTTP and stdio)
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

# 3. Download the embedding model (about 130 MB)
scripts/download_model.sh

# 4. Run. The first start embeds all reviews (about 3.5 minutes); later starts take seconds.
export ANTHROPIC_API_KEY=your-key
mvn spring-boot:run
```

Open http://localhost:8080.

Run the tests with `mvn test`.

### With Docker

Steps 1–3 above are still needed, because the data and the model are mounted into the container, not included in the image. Then:

```bash
export ANTHROPIC_API_KEY=your-key
docker compose up --build
```

The image is about 530 MB (JRE and app; ONNX Runtime includes native libraries for Linux, macOS and Windows on Intel and ARM).

### Configuration

`src/main/resources/application.yml`:

| Setting | Default | Meaning |
|---|---|---|
| `shop-assistant.model` | `claude-opus-5-5` | Claude model |
| `shop-assistant.max-rows` | `200` | rows returned to Claude per query |
| `shop-assistant.query-timeout-seconds` | `10` | query timeout |
| `shop-assistant.max-tool-calls` | `8` | maximum tool calls per question |
| `shop-assistant.embedding-model-path` | `models/multilingual-e5-small` | where the embedding model is |

### API

```bash
# Ask a question (Claude + tools)
curl -X POST localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{"question": "Which states have the most customers?"}'

# Search reviews directly (no Claude, free). keywords is optional: with it, the search is hybrid
curl -G localhost:8080/api/search --data-urlencode "q=I did not receive the invoice" \
  --data-urlencode "keywords=nota fiscal" -d limit=5
```

`POST /api/chat/stream` takes the same body and sends server-sent events instead: `thinking` (a piece of Claude's thinking summary), `text` (a piece of Claude's text as it's written), `step` (a finished tool call), then `done` (the full response) or `error`. The chat page uses this one.

The `/api/chat` response contains `answer`, `steps` (each tool call with its input and results, or an error), and the token counts and time.

## Project structure

```
Dockerfile, compose.yaml        container setup
scripts/
  build_db.sh, build_db.sql     CSV files → data/olist.db
  mcp-stdio.sh                  starts the MCP server over stdio
  download_model.sh             embedding model → models/
src/main/kotlin/com/shopassistant/
  chat/ChatService.kt           agent loop: Claude ↔ tools
  chat/Tools.kt                 run_sql and search_reviews
  chat/Prompts.kt               system prompt
  db/SqlRunner.kt               read-only query runner with limits
  db/SchemaService.kt           schema description for the prompt
  rag/Embedder.kt               text → vector (ONNX, local)
  rag/ReviewIndex.kt            vector + keyword (FTS5) index, hybrid search
  mcp/McpTools.kt               the tools served over MCP
  web/ChatController.kt         POST /api/chat and /api/chat/stream
  web/SearchController.kt       GET /api/search
src/main/resources/static/
  index.html                    chat page
src/test/kotlin/…/SqlRunnerTest.kt        SQL safety tests
src/test/kotlin/…/eval/RetrievalEvalTest.kt  review search evaluation
eval/retrieval/
  cases.json                    test searches and relevance keywords
  report.md                     latest results
```

## Roadmap

See [plan.md](plan.md) for details.

- [x] Clean SQLite database from the Olist CSV files
- [x] Web chat: question → SQL → answer, with self-correction and safety checks
- [x] Search reviews by meaning: local multilingual embeddings, a `search_reviews` tool, and SQL filters
- [x] Search quality evaluation, which found and fixed a data bug
- [x] Hybrid search (keywords + vectors): precision@10 from 59% to 89%
- [x] MCP server: the same tools for Claude Code (HTTP) and Claude Desktop (stdio)
- [x] Streaming answers and live tool steps
- [x] Docker setup
- [x] Demo GIF

## License

The code is released under the MIT license. The Olist dataset is licensed separately under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) and isn't included in this repository. The multilingual-e5-small model is MIT-licensed and downloaded separately.
