# Plan

Ask questions about an online shop's data in plain language. Claude answers by querying a local SQLite database (orders) and searching customer reviews by meaning.

Stack: Kotlin, Spring Boot 4, Anthropic Java SDK (Claude Opus 5.5), SQLite.
Data: [Olist Brazilian e-commerce dataset](https://www.kaggle.com/datasets/olistbr/brazilian-ecommerce): about 100k orders and reviews, 2016–2018.

## Done

### 1. Database
- [x] Load the Olist CSV files into `data/olist.db` (`scripts/build_db.sh`)
- [x] Use clear column names and real types, and translate product categories to English
- [x] Add indexes, and check row counts and the links between tables

### 2. Web chat, version 1 (question → SQL → answer)
- [x] The agent loop with a `run_sql` tool, written by hand with the Anthropic SDK (`ChatService.kt`)
- [x] Schema and instructions in the system prompt, with prompt caching
- [x] When a query fails, Claude reads the error and tries again
- [x] Safety: read-only connection, a single `SELECT` only, a row limit and a timeout (`SqlRunnerTest.kt`)
- [x] Chat page that shows the answer, the SQL that ran, the result tables, time and tokens

### 3. Search reviews by meaning (the RAG part)
- [x] Embed review texts locally with multilingual-e5-small (ONNX Runtime in the JVM, no extra API key)
- [x] Store the vectors in the `review_embeddings` table of `olist.db`. Search exactly in memory: at about 41k reviews it takes milliseconds, so there's no vector index (sqlite-vec etc.)
- [x] `search_reviews` tool: English question → matching Portuguese reviews
- [x] Optional `filter_sql`, so Claude can combine SQL and search, e.g. "late orders from RJ with a low score"

### 4. Measure search quality
- [x] 21 English test searches with Portuguese keyword labels (`eval/retrieval/cases.json`)
- [x] Free check run in code, no Claude calls: precision@10 and star agreement (`RetrievalEvalTest.kt`, report in `eval/retrieval/report.md`)
- [x] Found and fixed: 260 reviews with no real text (".", "****") were indexed and filled the results for rare topics
- [x] Baseline: **59% precision@10**, 64% precision@5, 88% star agreement. Weak on rare keyword topics (invoice: 376 matching reviews exist, only 1 in the top 10)
- [ ] Later, optional: test questions for the full chat answers (this one calls Claude and costs money)

### 5. Hybrid search
- [x] Keyword search with SQLite FTS5 (accents ignored), combined with search by meaning by reciprocal rank fusion
- [x] `search_reviews` takes optional Portuguese `keywords`; the prompt tells Claude to pass them
- [x] Search-quality check, both modes: precision@10 **59% → 89%**, precision@5 64% → 93%, no search got worse

### 6. MCP server
- [x] `get_schema`, `run_sql` and `search_reviews` over MCP with Spring AI (`McpTools.kt`), reusing the chat's tool code
- [x] Streamable HTTP at `/mcp` inside the app, for Claude Code
- [x] stdio mode (`scripts/mcp-stdio.sh`, no web server and no API key), for Claude Desktop
- [x] Tested with raw MCP messages over both transports: handshake, tool list, tool calls, and a blocked `DELETE`
- [ ] Try it in Claude Desktop / Claude Code and record a short demo

## Next

### 7. Make it presentable
- [x] README: what it does, how it works (diagram), evaluation results, setup, MCP
- [x] Streaming answers: `POST /api/chat/stream` (server-sent events); the page shows each tool step live, then the answer
- [x] Docker: multi-stage `Dockerfile` and `compose.yaml` (data and model mounted); tested: starts in ~8 s, search and MCP work
- [x] Pushed to GitHub
- [ ] Demo GIF or screenshots of a review search and of Claude Code using the MCP tools (needs a screen recording)
- [x] Live progress checked in the browser: tool steps and a thinking summary stream; the API sends the final text in a quick burst after thinking
