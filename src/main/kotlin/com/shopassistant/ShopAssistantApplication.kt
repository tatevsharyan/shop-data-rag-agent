package com.shopassistant

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Lazy

@SpringBootApplication
@ConfigurationPropertiesScan
class ShopAssistantApplication {
    /** Reads ANTHROPIC_API_KEY from the environment. */
    @Bean(destroyMethod = "close")
    @Lazy
    fun anthropicClient(): AnthropicClient = AnthropicOkHttpClient.fromEnv()
}

fun main(args: Array<String>) {
    runApplication<ShopAssistantApplication>(*args)
}
