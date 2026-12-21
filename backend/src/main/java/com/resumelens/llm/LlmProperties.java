package com.resumelens.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm")
public record LlmProperties(
        String apiKey,
        String baseUrl,
        String model,
        int connectTimeoutMs,
        int readTimeoutMs,
        int maxRetries,
        long retryBackoffMs
) {
}