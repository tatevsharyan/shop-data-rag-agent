package com.shopassistant.chat

/** One earlier turn of the conversation, sent back by the browser. */
data class ChatTurn(val role: String, val text: String)

data class ChatRequest(val question: String, val history: List<ChatTurn> = emptyList())

/** One tool call Claude made while answering, shown in the UI. */
data class ToolStep(
    val tool: String,                    // run_sql or search_reviews
    val sql: String? = null,             // run_sql: the query; search_reviews: the optional filter
    val searchQuery: String? = null,     // search_reviews: what to look for
    val keywords: String? = null,        // search_reviews: Portuguese keywords (hybrid search)
    val columns: List<String> = emptyList(),
    val rows: List<List<Any?>> = emptyList(),
    val truncated: Boolean = false,
    val error: String? = null,
)

data class ChatResponse(
    val answer: String,
    val steps: List<ToolStep>,
    val inputTokens: Long,
    val outputTokens: Long,
    val cachedTokens: Long,
    val durationMs: Long,
)
