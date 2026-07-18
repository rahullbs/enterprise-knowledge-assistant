package com.enterprise.knowledge.dto;

import com.enterprise.knowledge.entity.DocumentStatus;
import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(UUID id, String filename, String contentType, long sizeBytes,
                               String checksumSha256, DocumentStatus status, Instant createdAt) {
}
