package com.shopassistant.chat

import com.anthropic.client.AnthropicClient
import com.anthropic.helpers.BetaMessageAccumulator
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral
import com.anthropic.models.beta.messages.BetaContentBlockParam
import com.anthropic.models.beta.messages.BetaMessage
import com.anthropic.models.beta.messages.BetaMessageParam
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaRawMessageStreamEvent
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.BetaTextBlockParam
import com.anthropic.models.beta.messages.BetaThinkingConfigAdaptive
import com.anthropic.models.beta.messages.BetaToolResultBlockParam
import com.anthropic.models.beta.messages.MessageCreateParams
import com.shopassistant.AppProperties
import com.shopassistant.db.SchemaService
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service

/** Receives progress while a question is being answered (used for streaming to the browser). */
interface ChatListener {
    /** A piece of text from Claude as it is written. Text written before a tool call is a preamble, not the answer. */
    fun onText(delta: String) {}

    /** A piece of the summary of Claude's thinking, as it is written. */
    fun onThinking(delta: String) {}

    /** A tool call has finished. */
    fun onStep(step: ToolStep) {}
}

/**
 * The agent loop: send the question to Claude with the tools,
 * run each tool call it makes, send the results back, and repeat
 * until Claude gives a final answer. Responses are streamed, so progress
 * can be shown while Claude works.
 */
@Service
class ChatService(
    @Lazy private val client: AnthropicClient, // created on first use, so MCP-only mode needs no API key
    private val tools: Tools,
    private val props: AppProperties,
    schema: SchemaService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    // Same text on every request, so Claude can cache it (schema + instructions).
    private val systemPrompt = BetaTextBlockParam.builder()
        .text(Prompts.system(schema.description, props.maxRows))
        .cacheControl(BetaCacheControlEphemeral.builder().build())
        .build()

    fun ask(request: ChatRequest, listener: ChatListener = object : ChatListener {}): ChatResponse {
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
            // Summarized thinking streams while Claude reasons, so the page can show what it is doing.
            .thinking(BetaThinkingConfigAdaptive.builder().display(BetaThinkingConfigAdaptive.Display.SUMMARIZED).build())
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
            val response = streamOnce(builder.build(), listener)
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
                listener.onStep(outcome.step)
                BetaContentBlockParam.ofToolResult(
                    BetaToolResultBlockParam.builder().toolUseId(use.id()).content(outcome.content).isError(outcome.isError).build(),
                )
            }
            builder.addMessage(BetaMessageParam.ofUserOfContentBlockParams(results))
        }
    }

    /**
     * One streamed request: pass text to the listener as it arrives and return the complete message.
     * (eager_input_streaming is left off: tool inputs here are short SQL strings, and keeping it off
     * keeps the API's strict schema check on them.)
     */
    private fun streamOnce(params: MessageCreateParams, listener: ChatListener): BetaMessage {
        val accumulator = BetaMessageAccumulator.create()
        val started = System.currentTimeMillis()
        client.beta().messages().createStreaming(params).use { stream ->
            stream.stream().forEach { event ->
                // Timing of each stream event, to see when text arrives (enable with DEBUG logging for this class).
                if (log.isDebugEnabled) log.debug("stream +{} ms {}", System.currentTimeMillis() - started, describe(event))
                accumulator.accumulate(event)
                event.contentBlockDelta().ifPresent { block ->
                    val delta = block.delta()
                    delta.text().ifPresent { listener.onText(it.text()) }
                    delta.thinking().ifPresent { if (it.thinking().isNotEmpty()) listener.onThinking(it.thinking()) }
                }
            }
        }
        return accumulator.message()
    }

    private fun describe(e: BetaRawMessageStreamEvent): String = when {
        e.messageStart().isPresent -> "message_start"
        e.contentBlockStart().isPresent -> "block_start " + e.contentBlockStart().get().contentBlock().let {
            when {
                it.text().isPresent -> "text"
                it.thinking().isPresent -> "thinking"
                it.toolUse().isPresent -> "tool_use"
                else -> "other"
            }
        }
        e.contentBlockDelta().isPresent -> "delta " + e.contentBlockDelta().get().delta().let {
            when {
                it.text().isPresent -> "text (${it.text().get().text().length} chars)"
                it.thinking().isPresent -> "thinking"
                it.inputJson().isPresent -> "tool input"
                it.signature().isPresent -> "signature"
                else -> "other"
            }
        }
        e.contentBlockStop().isPresent -> "block_stop"
        e.messageDelta().isPresent -> "message_delta"
        e.messageStop().isPresent -> "message_stop"
        else -> "other"
    }

    private fun finish(
        answer: String, steps: List<ToolStep>, inputTokens: Long, outputTokens: Long, cachedTokens: Long, started: Long,
    ) = ChatResponse(answer, steps, inputTokens, outputTokens, cachedTokens, System.currentTimeMillis() - started)
}
