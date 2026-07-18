package com.enterprise.knowledge.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SemanticSearchRequest(
        @NotBlank @Size(max = 5000) String query,
        @DecimalMin("0.0") @DecimalMax("1.0") Double similarityThreshold,
        @DecimalMin("1") @DecimalMax("50") Integer topK,
        @Size(max = 100) List<UUID> documentIds,
        @Size(max = 10) List<String> contentTypes,
        Instant createdFrom,
        Instant createdTo) {
}
