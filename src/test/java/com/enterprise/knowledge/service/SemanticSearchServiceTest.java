package com.enterprise.knowledge.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.dto.SemanticSearchRequest;
import com.enterprise.knowledge.embedding.EmbeddingService;
import com.enterprise.knowledge.repository.DocumentVectorRepository;
import com.enterprise.knowledge.retrieval.VectorSearchCriteria;
import com.enterprise.knowledge.retrieval.VectorSearchHit;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SemanticSearchServiceTest {

    @Mock
    private EmbeddingService embeddingService;
    @Mock
    private DocumentVectorRepository documentVectorRepository;

    @Test
    void embedsTheQueryAndAppliesDefaultSearchControls() {
        SemanticSearchService service = new SemanticSearchService(embeddingService, documentVectorRepository, properties());
        UUID ownerId = UUID.randomUUID();
        VectorSearchHit hit = new VectorSearchHit(UUID.randomUUID(), UUID.randomUUID(), 0, "Relevant text", "guide.txt",
                "text/plain", 0.91);
        when(embeddingService.embed("How does it work?")).thenReturn(new float[]{0.1f, 0.2f});
        when(documentVectorRepository.search(eq(ownerId), any(float[].class), any(VectorSearchCriteria.class)))
                .thenReturn(List.of(hit));

        var response = service.search(ownerId, new SemanticSearchRequest("How does it work?", null, null,
                List.of(), List.of("text/plain"), null, null));

        ArgumentCaptor<VectorSearchCriteria> criteria = ArgumentCaptor.forClass(VectorSearchCriteria.class);
        verify(documentVectorRepository).search(eq(ownerId), any(float[].class), criteria.capture());
        assertThat(criteria.getValue().topK()).isEqualTo(5);
        assertThat(criteria.getValue().similarityThreshold()).isEqualTo(0.7);
        assertThat(response.results()).singleElement().extracting(result -> result.filename()).isEqualTo("guide.txt");
    }

    private ApplicationProperties properties() {
        return new ApplicationProperties(
                new ApplicationProperties.Storage("bucket", "ap-south-1", "", false),
                new ApplicationProperties.Ai("ap-south-1", "chat", "embedding", 1024, 1000, 200, 1024, 0.2),
                new ApplicationProperties.Search(5, 0.7),
                new ApplicationProperties.Cache(300, 300, 1800),
                new ApplicationProperties.Security(new ApplicationProperties.Jwt("issuer",
                        "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=", 900, 3600)),
                new ApplicationProperties.Messaging("uploaded", "extracted"));
    }
}
