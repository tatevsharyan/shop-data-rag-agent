package com.shopassistant.web

import com.shopassistant.chat.ChatListener
import com.shopassistant.chat.ChatRequest
import com.shopassistant.chat.ChatResponse
import com.shopassistant.chat.ChatService
import com.shopassistant.chat.ToolStep
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.concurrent.Executors

@RestController
@RequestMapping("/api")
class ChatController(private val chatService: ChatService) {

    private val log = LoggerFactory.getLogger(javaClass)
    private val executor = Executors.newVirtualThreadPerTaskExecutor()

    /** Answer in one response, when everything is done. */
    @PostMapping("/chat")
    fun chat(@RequestBody request: ChatRequest): ChatResponse {
        require(request.question.isNotBlank()) { "Question is empty." }
        return chatService.ask(request)
    }

    /**
     * Same answer as server-sent events, so the page can show progress:
     * `thinking` (a piece of Claude's thinking summary), `text` (a piece of Claude's text), `step` (a finished tool call), then `done` (the full response) or `error`.
     */
    @PostMapping("/chat/stream")
    fun chatStream(@RequestBody request: ChatRequest): SseEmitter {
        require(request.question.isNotBlank()) { "Question is empty." }
        val emitter = SseEmitter(300_000L)
        executor.execute {
            try {
                val response = chatService.ask(request, object : ChatListener {
                    override fun onText(delta: String) = emitter.send(SseEmitter.event().name("text").data(mapOf("text" to delta)))
                    override fun onThinking(delta: String) = emitter.send(SseEmitter.event().name("thinking").data(mapOf("text" to delta)))
                    override fun onStep(step: ToolStep) = emitter.send(SseEmitter.event().name("step").data(step))
                })
                emitter.send(SseEmitter.event().name("done").data(response))
                emitter.complete()
            } catch (e: Exception) {
                log.warn("Streaming answer failed: {}", e.toString())
                runCatching {
                    emitter.send(SseEmitter.event().name("error").data(mapOf("message" to (e.message ?: "Unexpected error"))))
                    emitter.complete()
                }
            }
        }
        return emitter
    }

    @PreDestroy
    fun shutdown() = executor.shutdown()
}
