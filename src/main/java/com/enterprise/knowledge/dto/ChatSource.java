package com.enterprise.knowledge.dto;

import java.util.UUID;

public record ChatSource(int citation, UUID documentId, UUID chunkId, String filename, int chunkIndex,
                         double similarity, String excerpt) {
}
