package com.shopassistant.mcp

import com.shopassistant.AppProperties
import com.shopassistant.chat.Prompts
import com.shopassistant.chat.Tools
import com.shopassistant.db.SchemaService
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

/**
 * The shop tools served over MCP, so any MCP client (Claude Code, Claude Desktop, ...) can use them.
 * They call the same Tools code as the web chat, so the safety rules and output are identical.
 * Here the client's own model does the reasoning; this server only runs the tools.
 */
@Component
class McpTools(
    private val tools: Tools,
    private val schema: SchemaService,
    private val props: AppProperties,
) {

    @McpTool(
        name = "get_schema",
        description = "Call this first. Returns how to use the other tools and the database schema " +
            "(tables, columns with notes, row counts) of the Olist online shop data.",
        annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
    )
    fun getSchema(): String = Prompts.guide(props.maxRows) + "\n\nDatabase schema:\n\n" + schema.description

    @McpTool(
        name = "run_sql",
        description = "Run one read-only SQLite SELECT query against the shop database and get the rows back as JSON. " +
            "Use it for counts, sums, averages, rankings and any exact fact. Results are capped at the configured row limit.",
        annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
    )
    fun runSql(
        @McpToolParam(description = "A single SELECT (or WITH ... SELECT) statement.", required = true) sql: String,
    ): String = call("run_sql", mapOf("sql" to sql))

    @McpTool(
        name = "search_reviews",
        description = "Find customer reviews (written in Portuguese) by meaning, from an English description, plus optional " +
            "Portuguese keywords for a hybrid search. Returns the best matches with score (1-5), order_id, text and " +
            "similarity. Returns examples, not counts.",
        annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
    )
    fun searchReviews(
        @McpToolParam(description = "What the reviews should be about, e.g. 'product arrived broken'.", required = true)
        query: String,
        @McpToolParam(
            description = "Optional but recommended. Comma-separated Portuguese words a matching review would contain; " +
                "a trailing * matches any ending. E.g. 'quebrad*, danificad*' or 'nota fiscal'.",
            required = false,
        )
        keywords: String?,
        @McpToolParam(
            description = "Optional. A SELECT whose first column is review_id, to search only those reviews.",
            required = false,
        )
        filter_sql: String?,
        @McpToolParam(description = "How many reviews to return, 1 to 30. Default 10.", required = false)
        limit: Int?,
    ): String = call(
        "search_reviews",
        mapOf("query" to query, "keywords" to keywords, "filter_sql" to filter_sql, "limit" to limit),
    )

    /** Runs the shared tool; an error becomes an MCP tool error so the client's model can fix its call. */
    private fun call(name: String, input: Map<String, Any?>): String {
        val outcome = tools.run(name, input)
        if (outcome.isError) throw IllegalArgumentException(outcome.content)
        return outcome.content
    }
}
