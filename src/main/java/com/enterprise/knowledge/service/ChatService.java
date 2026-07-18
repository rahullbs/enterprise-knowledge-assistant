package com.enterprise.knowledge.service;

import com.enterprise.knowledge.bedrock.LLMService;
import com.enterprise.knowledge.cache.CacheNames;
import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.dto.ChatResponse;
import com.enterprise.knowledge.dto.ChatSource;
import com.enterprise.knowledge.dto.SemanticSearchRequest;
import com.enterprise.knowledge.dto.SemanticSearchResponse;
import com.enterprise.knowledge.dto.SemanticSearchResult;
import com.enterprise.knowledge.retrieval.RagPromptBuilder;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

@Service
public class ChatService {

    private static final String NO_CONTEXT_ANSWER =
            "I could not find enough relevant information in your available documents to answer that question.";

    private final SemanticSearchService semanticSearchService;
    private final RagPromptBuilder ragPromptBuilder;
    private final LLMService llmService;
    private final MeterRegistry meterRegistry;

    public ChatService(SemanticSearchService semanticSearchService, RagPromptBuilder ragPromptBuilder,
                       LLMService llmService, MeterRegistry meterRegistry) {
        this.semanticSearchService = semanticSearchService;
        this.ragPromptBuilder = ragPromptBuilder;
        this.llmService = llmService;
        this.meterRegistry = meterRegistry;
    }

    @Cacheable(cacheNames = CacheNames.CHAT, key = "@cacheKeyFactory.chat(#ownerId, #request)",
            unless = "#result.sources().isEmpty()")
    public ChatResponse chat(UUID ownerId, ChatRequest request) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            SemanticSearchResponse retrieval = semanticSearchService.search(ownerId, new SemanticSearchRequest(
                    request.question(), request.similarityThreshold(), request.topK(), request.documentIds(),
                    request.contentTypes(), request.createdFrom(), request.createdTo()));
            if (retrieval.results().isEmpty()) {
                return new ChatResponse(NO_CONTEXT_ANSWER, List.of());
            }
            String answer = llmService.generate(ragPromptBuilder.systemPrompt(),
                    ragPromptBuilder.userPrompt(request.question(), retrieval.results()));
            return new ChatResponse(answer, toSources(retrieval.results()));
        } finally {
            sample.stop(Timer.builder("knowledge.chat.latency")
                    .description("Retrieval-Augmented Generation chat latency")
                    .register(meterRegistry));
        }
    }

    private List<ChatSource> toSources(List<SemanticSearchResult> results) {
        return java.util.stream.IntStream.range(0, results.size())
                .mapToObj(index -> toSource(index + 1, results.get(index)))
                .toList();
    }

    private ChatSource toSource(int citation, SemanticSearchResult result) {
        return new ChatSource(citation, result.documentId(), result.chunkId(), result.filename(), result.chunkIndex(),
                result.similarity(), excerpt(result.content()));
    }

    private String excerpt(String content) {
        int maximumLength = 500;
        return content.length() <= maximumLength ? content : content.substring(0, maximumLength - 1) + "…";
    }
}
