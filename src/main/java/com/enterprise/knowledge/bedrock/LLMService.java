package com.enterprise.knowledge.bedrock;

public interface LLMService {

    String generate(String systemPrompt, String userPrompt);
}
