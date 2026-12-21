package com.resumelens.llm;

public interface LlmClient {
    String completeJson(String systemPrompt, String userPrompt);
    String modelName();
}