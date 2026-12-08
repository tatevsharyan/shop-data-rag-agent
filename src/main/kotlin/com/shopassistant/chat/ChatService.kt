package com.shopassistant.chat

import com.anthropic.client.AnthropicClient
import com.anthropic.core.JsonValue
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral
import com.anthropic.models.beta.messages.BetaContentBlockParam
import com.anthropic.models.beta.messages.BetaMessage
import com.anthropic.models.beta.messages.BetaMessageParam
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.BetaTextBlockParam
import com.anthropic.models.beta.messages.BetaTool
import com.anthropic.models.beta.messages.BetaToolResultBlockParam
import com.anthropic.models.beta.messages.BetaToolUseBlock
import com.anthropic.models.beta.messages.MessageCreateParams
import com.shopassistant.AppProperties
import com.shopassistant.db.SchemaService
import com.shopassistant.db.SqlRunner
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.json.JsonMapper

/**
 * The agent loop: send the question to Claude with a run_sql tool,
 * run each query it asks for, send the results back, and repeat
 * until Claude gives a final answer.
 */
@Service
class ChatService(
    private val client: AnthropicClient,
    private val sqlRunner: SqlRunner,
    private val props: AppProperties,
    private val json: JsonMapper,
    schema: SchemaService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val runSqlTool: BetaTool = BetaTool.builder()
        .name("run_sql")
        .description(
            "Run one read-only SQLite SELECT query against the shop database and get the rows back as JSON. " +
                "Returns an error message if the query is invalid.",
        )
        .inputSchema(
            BetaTool.InputSchema.builder()
                .properties(
                    JsonValue.from(
                        mapOf(
                            "sql" to mapOf("type" to "string", "description" to "A single SELECT (or WITH ... SELECT) statement."),
                        ),
                    ),
                )
                .addRequired("sql")
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build(),
        )
        .strict(true)
        .build()

    // Same text on every request, so Claude can cache it (schema + instructions).
    private val systemPrompt = BetaTextBlockParam.builder()
        .text(Prompts.system(schema.description, props.maxRows))
        .cacheControl(BetaCacheControlEphemeral.builder().build())
        .build()

    fun ask(request: ChatRequest): ChatResponse {
        val started = System.currentTimeMillis()
        val steps = mutableListOf<QueryStep>()
        var inputTokens = 0L
        var outputTokens = 0L
        var cachedTokens = 0L

        val builder = MessageCreateParams.builder()
            .model(props.model)
            .maxTokens(16_000L)
            .systemOfBetaTextBlockParams(listOf(systemPrompt))
            .addTool(runSqlTool)
            .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.MEDIUM).build())
            // If a safety check declines the request, the API retries it on a fallback model.
            .fallbacksDefault()
            .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)

        request.history.forEach { turn ->
            when (turn.role) {
                "user" -> builder.addMessage(BetaMessageParam.ofUser(turn.text))
                "assistant" -> builder.addMessage(BetaMessageParam.ofAssistant(turn.text))
            }
        }
        builder.addUserMessage(request.question)

        var toolCalls = 0
        while (true) {
            val response: BetaMessage = client.beta().messages().create(builder.build())
            response.usage().let {
                inputTokens += it.inputTokens()
                outputTokens += it.outputTokens()
                cachedTokens += it.cacheReadInputTokens().orElse(0L)
            }
            val stopReason = response.stopReason().orElse(null)
            val toolUses = response.content().mapNotNull { it.toolUse().orElse(null) }

            if (stopReason == BetaStopReason.REFUSAL) {
                return finish("Sorry, I can't help with that request.", steps, inputTokens, outputTokens, cachedTokens, started)
            }
            if (stopReason != BetaStopReason.TOOL_USE || toolUses.isEmpty()) {
                val text = response.content().mapNotNull { it.text().orElse(null)?.text() }.joinToString("\n").trim()
                val answer = when {
                    stopReason == BetaStopReason.MAX_TOKENS -> "$text\n\n(The answer was cut off because it got too long.)"
                    text.isEmpty() -> "I couldn't produce an answer. Please try rephrasing the question."
                    else -> text
                }
                return finish(answer, steps, inputTokens, outputTokens, cachedTokens, started)
            }

            toolCalls += toolUses.size
            if (toolCalls > props.maxToolCalls) {
                return finish(
                    "I ran too many queries without finding an answer. Please make the question more specific.",
                    steps, inputTokens, outputTokens, cachedTokens, started,
                )
            }

            // Keep Claude's whole reply (including thinking blocks) unchanged, then add the tool results.
            builder.addMessage(response)
            val results = toolUses.map { use -> BetaContentBlockParam.ofToolResult(runTool(use, steps)) }
            builder.addMessage(BetaMessageParam.ofUserOfContentBlockParams(results))
        }
    }

    private fun runTool(use: BetaToolUseBlock, steps: MutableList<QueryStep>): BetaToolResultBlockParam {
        val result = BetaToolResultBlockParam.builder().toolUseId(use.id())
        if (use.name() != "run_sql") {
            return result.content("Unknown tool: ${use.name()}").isError(true).build()
        }
        val sql = use._input().convert(Map::class.java)?.get("sql") as? String
        if (sql.isNullOrBlank()) {
            return result.content("Missing 'sql' input.").isError(true).build()
        }
        return try {
            val r = sqlRunner.run(sql)
            log.info("SQL ok ({} rows): {}", r.rows.size, sql.replace(Regex("\\s+"), " "))
            steps += QueryStep(sql, r.columns, r.rows, r.truncated)
            val payload = mapOf(
                "columns" to r.columns,
                "rows" to r.rows,
                "row_count" to r.rows.size,
                "truncated" to r.truncated,
            )
            result.content(json.writeValueAsString(payload)).build()
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            log.info("SQL failed: {} -- {}", message, sql.replace(Regex("\\s+"), " "))
            steps += QueryStep(sql, error = message)
            result.content("Query failed: $message").isError(true).build()
        }
    }

    private fun finish(
        answer: String, steps: List<QueryStep>, inputTokens: Long, outputTokens: Long, cachedTokens: Long, started: Long,
    ) = ChatResponse(answer, steps, inputTokens, outputTokens, cachedTokens, System.currentTimeMillis() - started)
}
