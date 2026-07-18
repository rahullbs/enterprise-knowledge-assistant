package com.enterprise.knowledge.service;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.cache.CacheNames;
import com.enterprise.knowledge.dto.SemanticSearchRequest;
import com.enterprise.knowledge.dto.SemanticSearchResponse;
import com.enterprise.knowledge.dto.SemanticSearchResult;
import com.enterprise.knowledge.embedding.EmbeddingService;
import com.enterprise.knowledge.exception.SearchValidationException;
import com.enterprise.knowledge.repository.DocumentVectorRepository;
import com.enterprise.knowledge.retrieval.VectorSearchCriteria;
import com.enterprise.knowledge.retrieval.VectorSearchHit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

@Service
public class SemanticSearchService {

    private static final Set<String> SUPPORTED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain");

    private final EmbeddingService embeddingService;
    private final DocumentVectorRepository documentVectorRepository;
    private final ApplicationProperties.Search searchProperties;

    public SemanticSearchService(EmbeddingService embeddingService, DocumentVectorRepository documentVectorRepository,
                                 ApplicationProperties applicationProperties) {
        this.embeddingService = embeddingService;
        this.documentVectorRepository = documentVectorRepository;
        this.searchProperties = applicationProperties.search();
    }

    @Cacheable(cacheNames = CacheNames.SEMANTIC_SEARCH,
            key = "@cacheKeyFactory.search(#ownerId, #request)", unless = "#result.resultCount() == 0")
    public SemanticSearchResponse search(UUID ownerId, SemanticSearchRequest request) {
        validateDateRange(request);
        List<String> contentTypes = normalizeContentTypes(request.contentTypes());
        VectorSearchCriteria criteria = new VectorSearchCriteria(
                request.topK() == null ? searchProperties.defaultTopK() : request.topK(),
                request.similarityThreshold() == null ? searchProperties.defaultSimilarityThreshold()
                        : request.similarityThreshold(),
                request.documentIds() == null ? List.of() : List.copyOf(request.documentIds()),
                contentTypes,
                request.createdFrom(),
                request.createdTo());
        List<SemanticSearchResult> results = documentVectorRepository.search(ownerId,
                        embeddingService.embed(request.query().trim()), criteria)
                .stream()
                .map(this::toResult)
                .toList();
        return new SemanticSearchResponse(request.query(), results.size(), results);
    }

    private void validateDateRange(SemanticSearchRequest request) {
        if (request.createdFrom() != null && request.createdTo() != null
                && request.createdFrom().isAfter(request.createdTo())) {
            throw new SearchValidationException("createdFrom must not be after createdTo.");
        }
    }

    private List<String> normalizeContentTypes(List<String> contentTypes) {
        if (contentTypes == null) {
            return List.of();
        }
        List<String> normalized = contentTypes.stream()
                .map(type -> type == null ? "" : type.toLowerCase(Locale.ROOT).trim())
                .toList();
        if (normalized.stream().anyMatch(type -> !SUPPORTED_CONTENT_TYPES.contains(type))) {
            throw new SearchValidationException("contentTypes contains an unsupported document media type.");
        }
        return normalized;
    }

    private SemanticSearchResult toResult(VectorSearchHit hit) {
        return new SemanticSearchResult(hit.chunkId(), hit.documentId(), hit.chunkIndex(), hit.filename(),
                hit.contentType(), hit.content(), hit.similarity());
    }
}
