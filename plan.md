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
- [ ] Hybrid search (keywords with SQLite FTS5 + vectors), but only if step 4 shows it helps

## Next

### 4. Measure accuracy
- [ ] Write 30–50 test questions with known correct answers
- [ ] Retrieval check: for review questions, do the right reviews come back in the top 10?
- [ ] A runner that asks each question and checks the result
- [ ] Compare setups (schema only, with examples, with retries) and record the numbers in the README

### 5. MCP server
- [ ] Offer the same tools (`run_sql`, `search_reviews`, `get_schema`) over MCP with Spring AI
- [ ] Connect it to Claude Desktop / Claude Code and record a short demo

### 6. Make it presentable
- [ ] README: what it does, architecture diagram, how to run it, accuracy results
- [ ] Demo GIF or screenshots
- [ ] Streaming answers in the chat (show progress while Claude works)
- [ ] Docker setup so it runs with one command
- [ ] Push to GitHub
