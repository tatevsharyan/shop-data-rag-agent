package com.shopassistant.chat

/** One earlier turn of the conversation, sent back by the browser. */
data class ChatTurn(val role: String, val text: String)

data class ChatRequest(val question: String, val history: List<ChatTurn> = emptyList())

/** One SQL query Claude ran while answering, shown in the UI. */
data class QueryStep(
    val sql: String,
    val columns: List<String> = emptyList(),
    val rows: List<List<Any?>> = emptyList(),
    val truncated: Boolean = false,
    val error: String? = null,
)

data class ChatResponse(
    val answer: String,
    val steps: List<QueryStep>,
    val inputTokens: Long,
    val outputTokens: Long,
    val cachedTokens: Long,
    val durationMs: Long,
)
