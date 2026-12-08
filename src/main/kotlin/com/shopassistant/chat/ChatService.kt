package com.shopassistant.chat

import com.anthropic.client.AnthropicClient
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral
import com.anthropic.models.beta.messages.BetaContentBlockParam
import com.anthropic.models.beta.messages.BetaMessage
import com.anthropic.models.beta.messages.BetaMessageParam
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.BetaTextBlockParam
import com.anthropic.models.beta.messages.BetaToolResultBlockParam
import com.anthropic.models.beta.messages.MessageCreateParams
import com.shopassistant.AppProperties
import com.shopassistant.db.SchemaService
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service

/**
 * The agent loop: send the question to Claude with the tools,
 * run each tool call it makes, send the results back, and repeat
 * until Claude gives a final answer.
 */
@Service
class ChatService(
    @Lazy private val client: AnthropicClient, // created on first use, so MCP-only mode needs no API key
    private val tools: Tools,
    private val props: AppProperties,
    schema: SchemaService,
) {
    // Same text on every request, so Claude can cache it (schema + instructions).
    private val systemPrompt = BetaTextBlockParam.builder()
        .text(Prompts.system(schema.description, props.maxRows))
        .cacheControl(BetaCacheControlEphemeral.builder().build())
        .build()

    fun ask(request: ChatRequest): ChatResponse {
        val started = System.currentTimeMillis()
        val steps = mutableListOf<ToolStep>()
        var inputTokens = 0L
        var outputTokens = 0L
        var cachedTokens = 0L

        val builder = MessageCreateParams.builder()
            .model(props.model)
            .maxTokens(16_000L)
            .systemOfBetaTextBlockParams(listOf(systemPrompt))
            .apply { tools.definitions.forEach { addTool(it) } }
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
            val results = toolUses.map { use ->
                val outcome = tools.run(use.name(), use._input().convert(Map::class.java) ?: emptyMap<String, Any>())
                steps += outcome.step
                BetaContentBlockParam.ofToolResult(
                    BetaToolResultBlockParam.builder().toolUseId(use.id()).content(outcome.content).isError(outcome.isError).build(),
                )
            }
            builder.addMessage(BetaMessageParam.ofUserOfContentBlockParams(results))
        }
    }

    private fun finish(
        answer: String, steps: List<ToolStep>, inputTokens: Long, outputTokens: Long, cachedTokens: Long, started: Long,
    ) = ChatResponse(answer, steps, inputTokens, outputTokens, cachedTokens, System.currentTimeMillis() - started)
}
