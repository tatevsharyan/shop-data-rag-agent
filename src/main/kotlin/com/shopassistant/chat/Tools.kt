package com.shopassistant.chat

import com.anthropic.core.JsonValue
import com.anthropic.models.beta.messages.BetaTool
import com.shopassistant.db.SqlRunner
import com.shopassistant.rag.ReviewIndex
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/** Result of a tool call: text for Claude, and a step for the UI. */
data class ToolOutcome(val content: String, val isError: Boolean, val step: ToolStep)

/**
 * The two tools Claude can use:
 * - run_sql: exact numbers from the database
 * - search_reviews: find reviews by meaning, optionally limited by a SQL filter
 */
@Component
class Tools(
    private val sqlRunner: SqlRunner,
    private val reviewIndex: ReviewIndex,
    private val json: JsonMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    val definitions: List<BetaTool> = listOf(
        tool(
            name = "run_sql",
            description = "Run one read-only SQLite SELECT query against the shop database and get the rows back as JSON. " +
                "Use it for counts, sums, averages, rankings and any exact fact. Returns an error message if the query is invalid.",
            properties = mapOf(
                "sql" to mapOf("type" to "string", "description" to "A single SELECT (or WITH ... SELECT) statement."),
            ),
            required = listOf("sql"),
        ),
        tool(
            name = "search_reviews",
            description = "Find customer reviews by meaning, not exact words. Works across languages: describe what you are " +
                "looking for in English and it finds matching Portuguese reviews. Adding Portuguese keywords makes it a hybrid " +
                "search, which is much better for specific topics (invoices, tracking, sizes). Returns the closest reviews with their " +
                "score (1-5), order_id, text and a similarity value. Use it to learn what customers say about a topic. " +
                "It returns examples, not counts.",
            properties = mapOf(
                "query" to mapOf(
                    "type" to "string",
                    "description" to "What the reviews should be about, e.g. 'product arrived broken' or 'delivery was very late'.",
                ),
                "keywords" to mapOf(
                    "type" to "string",
                    "description" to "Optional but recommended. Comma-separated Portuguese words or phrases a matching review " +
                        "would contain, for keyword search alongside search by meaning. A trailing * matches any ending. " +
                        "Example for broken items: 'quebrad*, danificad*'. Example for invoices: 'nota fiscal'.",
                ),
                "filter_sql" to mapOf(
                    "type" to "string",
                    "description" to "Optional. A SELECT whose first column is review_id, to search only those reviews. " +
                        "Example: SELECT r.review_id FROM reviews r JOIN orders o USING (order_id) " +
                        "JOIN customers c USING (customer_id) WHERE c.state = 'SP' AND r.score <= 2",
                ),
                "limit" to mapOf("type" to "integer", "description" to "How many reviews to return, 1 to 30. Default 10."),
            ),
            required = listOf("query"),
        ),
    )

    fun run(name: String, input: Map<*, *>): ToolOutcome = when (name) {
        "run_sql" -> runSql(input["sql"] as? String)
        "search_reviews" -> searchReviews(
            input["query"] as? String,
            input["keywords"] as? String,
            input["filter_sql"] as? String,
            (input["limit"] as? Number)?.toInt() ?: 10,
        )
        else -> ToolOutcome("Unknown tool: $name", true, ToolStep(tool = name, error = "Unknown tool"))
    }

    private fun runSql(sql: String?): ToolOutcome {
        if (sql.isNullOrBlank()) return error("run_sql", "Missing 'sql' input.")
        return try {
            val r = sqlRunner.run(sql)
            log.info("run_sql ok ({} rows): {}", r.rows.size, oneLine(sql))
            val payload = mapOf("columns" to r.columns, "rows" to r.rows, "row_count" to r.rows.size, "truncated" to r.truncated)
            ToolOutcome(json.writeValueAsString(payload), false, ToolStep("run_sql", sql, columns = r.columns, rows = r.rows, truncated = r.truncated))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            log.info("run_sql failed: {} -- {}", message, oneLine(sql))
            ToolOutcome("Query failed: $message", true, ToolStep("run_sql", sql, error = message))
        }
    }

    private fun searchReviews(query: String?, keywords: String?, filterSql: String?, limit: Int): ToolOutcome {
        if (query.isNullOrBlank()) return error("search_reviews", "Missing 'query' input.")
        val k = limit.coerceIn(1, 30)
        return try {
            val candidates = filterSql?.takeIf { it.isNotBlank() }?.let { sql ->
                val r = sqlRunner.run(sql, maxRows = MAX_FILTER_ROWS)
                if (r.columns.firstOrNull()?.lowercase() != "review_id") {
                    throw IllegalArgumentException("filter_sql must return review_id as its first column.")
                }
                r.rows.mapNotNull { it[0] as? String }
            }
            val hits = reviewIndex.search(query, k, candidates, keywords?.takeIf { it.isNotBlank() })
            log.info("search_reviews '{}' keywords '{}' (filter: {} reviews) -> {} hits", query, keywords ?: "", candidates?.size ?: "none", hits.size)

            val forClaude = mapOf(
                "searched_reviews" to (candidates?.size ?: reviewIndex.size),
                "results" to hits.map {
                    mapOf(
                        "review_id" to it.reviewId, "order_id" to it.orderId, "score" to it.score, "created_at" to it.createdAt,
                        "title" to it.title, "message" to it.message, "similarity" to "%.3f".format(it.similarity).toDouble(),
                        "keyword_match" to it.keywordMatch,
                    )
                },
            )
            val step = ToolStep(
                tool = "search_reviews", sql = filterSql, searchQuery = query, keywords = keywords,
                columns = listOf("similarity", "keyword", "score", "title", "message"),
                rows = hits.map { listOf("%.3f".format(it.similarity), if (it.keywordMatch) "yes" else "", it.score, it.title, it.message) },
            )
            ToolOutcome(json.writeValueAsString(forClaude), false, step)
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            log.info("search_reviews failed: {}", message)
            ToolOutcome("Search failed: $message", true, ToolStep("search_reviews", filterSql, query, keywords, error = message))
        }
    }

    private fun error(tool: String, message: String) = ToolOutcome(message, true, ToolStep(tool, error = message))

    private fun oneLine(s: String) = s.replace(Regex("\\s+"), " ")

    private fun tool(name: String, description: String, properties: Map<String, Any>, required: List<String>): BetaTool =
        BetaTool.builder()
            .name(name)
            .description(description)
            .inputSchema(
                BetaTool.InputSchema.builder()
                    .properties(JsonValue.from(properties))
                    .required(required)
                    .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                    .build(),
            )
            .strict(true)
            .build()

    companion object {
        private const val MAX_FILTER_ROWS = 100_000
    }
}
