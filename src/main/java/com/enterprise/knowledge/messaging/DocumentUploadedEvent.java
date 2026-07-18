package com.enterprise.knowledge.messaging;

import java.time.Instant;
import java.util.UUID;

public record DocumentUploadedEvent(UUID documentId, Instant occurredAt) {
}
