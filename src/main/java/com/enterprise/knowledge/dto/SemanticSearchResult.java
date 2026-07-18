package com.enterprise.knowledge.dto;

import java.util.UUID;

public record SemanticSearchResult(UUID chunkId, UUID documentId, int chunkIndex, String filename,
                                   String contentType, String content, double similarity) {
}
