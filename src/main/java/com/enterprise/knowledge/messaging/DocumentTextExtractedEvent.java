package com.enterprise.knowledge.messaging;

import java.time.Instant;
import java.util.UUID;

public record DocumentTextExtractedEvent(UUID documentId, UUID documentTextId, Instant occurredAt) {
}
