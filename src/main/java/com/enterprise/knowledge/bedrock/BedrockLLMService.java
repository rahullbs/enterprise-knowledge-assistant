package com.enterprise.knowledge.bedrock;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.exception.LlmException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import org.springframework.stereotype.Service;

@Service
public class BedrockLLMService implements LLMService {

    private final BedrockRuntimeClient bedrockRuntimeClient;
    private final ObjectMapper objectMapper;
    private final String modelId;
    private final int maxTokens;
    private final double temperature;

    public BedrockLLMService(BedrockRuntimeClient bedrockRuntimeClient, ObjectMapper objectMapper,
                             ApplicationProperties applicationProperties) {
        this.bedrockRuntimeClient = bedrockRuntimeClient;
        this.objectMapper = objectMapper;
        this.modelId = applicationProperties.ai().chatModel();
        this.maxTokens = applicationProperties.ai().chatMaxTokens();
        this.temperature = applicationProperties.ai().chatTemperature();
    }

    @Override
    public String generate(String systemPrompt, String userPrompt) {
        try {
            NovaRequest request = new NovaRequest("messages-v1", List.of(new TextBlock(systemPrompt)),
                    List.of(new NovaMessage("user", List.of(new TextBlock(userPrompt)))),
                    new InferenceConfig(maxTokens, temperature));
            InvokeModelResponse response = bedrockRuntimeClient.invokeModel(InvokeModelRequest.builder()
                    .modelId(modelId)
                    .contentType("application/json")
                    .accept("application/json")
                    .body(SdkBytes.fromUtf8String(objectMapper.writeValueAsString(request)))
                    .build());
            return extractText(response.body().asUtf8String());
        } catch (SdkException exception) {
            throw new LlmException("Amazon Bedrock chat generation failed.", exception);
        } catch (Exception exception) {
            throw new LlmException("The Amazon Bedrock chat response was invalid.", exception);
        }
    }

    private String extractText(String responseJson) throws Exception {
        JsonNode content = objectMapper.readTree(responseJson).path("output").path("message").path("content");
        StringBuilder answer = new StringBuilder();
        for (JsonNode block : content) {
            answer.append(block.path("text").asText(""));
        }
        if (answer.isEmpty()) {
            throw new LlmException("Amazon Bedrock returned an empty chat response.");
        }
        return answer.toString().trim();
    }

    private record TextBlock(String text) { }

    private record NovaMessage(String role, List<TextBlock> content) { }

    private record InferenceConfig(int maxTokens, double temperature) { }

    private record NovaRequest(String schemaVersion, List<TextBlock> system, List<NovaMessage> messages,
                               InferenceConfig inferenceConfig) { }
}
