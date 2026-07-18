package com.enterprise.knowledge.retrieval;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VectorSearchCriteria(int topK, double similarityThreshold, List<UUID> documentIds,
                                   List<String> contentTypes, Instant createdFrom, Instant createdTo) {
}
