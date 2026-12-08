package com.shopassistant.web

import com.shopassistant.chat.ChatRequest
import com.shopassistant.chat.ChatResponse
import com.shopassistant.chat.ChatService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class ChatController(private val chatService: ChatService) {

    @PostMapping("/chat")
    fun chat(@RequestBody request: ChatRequest): ChatResponse {
        require(request.question.isNotBlank()) { "Question is empty." }
        return chatService.ask(request)
    }
}
