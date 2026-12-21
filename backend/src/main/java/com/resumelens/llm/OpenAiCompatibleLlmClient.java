package com.resumelens.llm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiCompatibleLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleLlmClient.class);

    private final LlmProperties props;
    private final RestClient restClient;

    public OpenAiCompatibleLlmClient(LlmProperties props) {
        this.props = props;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(props.connectTimeoutMs()))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(props.readTimeoutMs()));

        this.restClient = RestClient.builder()
                .baseUrl(props.baseUrl())
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String modelName() {
        return props.model();
    }

    @Override
    public String completeJson(String systemPrompt, String userPrompt) {
        if (props.apiKey() == null || props.apiKey().isBlank()) {
            throw new LlmException("LLM_API_KEY is not configured", false);
        }

        ChatRequest request = new ChatRequest(
                props.model(),
                0.0,
                Map.of("type", "json_object"),
                List.of(
                        new Message("system", systemPrompt),
                        new Message("user", userPrompt)
                )
        );

        int maxAttempts = Math.max(1, props.maxRetries() + 1);
        LlmException lastError = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ChatResponse response = restClient.post()
                        .uri("/chat/completions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + props.apiKey())
                        .body(request)
                        .retrieve()
                        .body(ChatResponse.class);

                if (response == null || response.choices() == null || response.choices().isEmpty()
                        || response.choices().get(0).message() == null
                        || response.choices().get(0).message().content() == null) {
                    throw new LlmException("Empty response from LLM provider", true);
                }

                return response.choices().get(0).message().content();

            } catch (RestClientResponseException ex) {
                int code = ex.getStatusCode().value();
                boolean retryable = code == 429 || code >= 500;
                lastError = new LlmException(
                        "LLM API returned HTTP " + code + ": " + ex.getResponseBodyAsString(),
                        ex,
                        retryable
                );
            } catch (ResourceAccessException ex) {
                lastError = new LlmException("LLM API network/timeout error: " + ex.getMessage(), ex, true);
            } catch (LlmException ex) {
                lastError = ex;
            }

            if (!lastError.isRetryable() || attempt == maxAttempts) {
                throw lastError;
            }

            long backoffMs = props.retryBackoffMs() * (1L << (attempt - 1));
            log.warn("LLM call attempt {}/{} failed ({}); retrying in {}ms",
                    attempt, maxAttempts, lastError.getMessage(), backoffMs);
            sleep(backoffMs);
        }

        throw lastError;
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmException("Interrupted while waiting to retry LLM call", e, false);
        }
    }

    private record ChatRequest(
            String model,
            double temperature,
            @JsonProperty("response_format") Map<String, String> responseFormat,
            List<Message> messages
    ) {}

    private record Message(String role, String content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatResponse(List<Choice> choices) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Choice(Message message) {}
}