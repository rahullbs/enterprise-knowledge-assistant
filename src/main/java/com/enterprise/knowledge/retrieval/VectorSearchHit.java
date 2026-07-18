package com.enterprise.knowledge.retrieval;

import java.util.UUID;

public record VectorSearchHit(UUID chunkId, UUID documentId, int chunkIndex, String content, String filename,
                              String contentType, double similarity) {
}
