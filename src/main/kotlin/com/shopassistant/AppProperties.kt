package com.shopassistant

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("shop-assistant")
data class AppProperties(
    val dbPath: String,
    val embeddingModelPath: String,
    val model: String,
    val maxRows: Int,
    val queryTimeoutSeconds: Int,
    val maxToolCalls: Int,
)
