package com.enterprise.knowledge.embedding;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.exception.EmbeddingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import org.springframework.stereotype.Service;

@Service
public class BedrockEmbeddingService implements EmbeddingService {

    private final BedrockRuntimeClient bedrockRuntimeClient;
    private final ObjectMapper objectMapper;
    private final String modelId;
    private final int dimensions;
    private final MeterRegistry meterRegistry;

    public BedrockEmbeddingService(BedrockRuntimeClient bedrockRuntimeClient, ObjectMapper objectMapper,
                                   ApplicationProperties applicationProperties, MeterRegistry meterRegistry) {
        this.bedrockRuntimeClient = bedrockRuntimeClient;
        this.objectMapper = objectMapper;
        this.modelId = applicationProperties.ai().embeddingModel();
        this.dimensions = applicationProperties.ai().embeddingDimensions();
        this.meterRegistry = meterRegistry;
    }

    @Override
    public float[] embed(String text) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            if (text == null || text.isBlank()) {
                throw new EmbeddingException("Cannot generate an embedding for empty text.");
            }
            String requestJson = objectMapper.writeValueAsString(new TitanEmbeddingRequest(text, dimensions, true));
            InvokeModelResponse response = bedrockRuntimeClient.invokeModel(InvokeModelRequest.builder()
                    .modelId(modelId)
                    .contentType("application/json")
                    .accept("application/json")
                    .body(SdkBytes.fromUtf8String(requestJson))
                    .build());
            return readEmbedding(response.body().asUtf8String());
        } catch (SdkException exception) {
            throw new EmbeddingException("Amazon Bedrock embedding generation failed.", exception);
        } catch (Exception exception) {
            throw new EmbeddingException("The Amazon Bedrock embedding response was invalid.", exception);
        } finally {
            sample.stop(Timer.builder("knowledge.embedding.latency")
                    .description("Amazon Bedrock embedding request latency")
                    .register(meterRegistry));
        }
    }

    private float[] readEmbedding(String responseJson) throws Exception {
        JsonNode values = objectMapper.readTree(responseJson).path("embedding");
        if (!values.isArray() || values.size() != dimensions) {
            throw new EmbeddingException("Amazon Bedrock returned an embedding with an unexpected dimension.");
        }
        float[] embedding = new float[dimensions];
        for (int index = 0; index < dimensions; index++) {
            embedding[index] = (float) values.get(index).asDouble();
        }
        return embedding;
    }

    private record TitanEmbeddingRequest(String inputText, int dimensions, boolean normalize) { }
}
