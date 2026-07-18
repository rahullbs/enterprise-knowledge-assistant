package com.enterprise.knowledge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application")
public record ApplicationProperties(
        Storage storage,
        Ai ai,
        Search search,
        Cache cache,
        Security security,
        Messaging messaging) {

    public record Storage(String bucket, String region, String endpoint, boolean pathStyleAccess) { }

    public record Ai(String region, String chatModel, String embeddingModel, int embeddingDimensions,
                     int chunkSize, int chunkOverlap, int chatMaxTokens, double chatTemperature) { }

    public record Search(int defaultTopK, double defaultSimilarityThreshold) { }

    public record Cache(long searchTtlSeconds, long chatTtlSeconds, long sessionTtlSeconds) { }

    public record Security(Jwt jwt) { }

    public record Jwt(String issuer, String secret, long accessTokenTtlSeconds, long refreshTokenTtlSeconds) { }

    public record Messaging(String documentUploadedTopic, String documentTextExtractedTopic) { }
}
