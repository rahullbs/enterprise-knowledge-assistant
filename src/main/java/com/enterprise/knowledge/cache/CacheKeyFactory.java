package com.enterprise.knowledge.cache;

import com.enterprise.knowledge.dto.ChatRequest;
import com.enterprise.knowledge.dto.SemanticSearchRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CacheKeyFactory {

    private final ObjectMapper objectMapper;

    public CacheKeyFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String search(UUID ownerId, SemanticSearchRequest request) {
        return cacheKey("search", ownerId, request);
    }

    public String chat(UUID ownerId, ChatRequest request) {
        return cacheKey("chat", ownerId, request);
    }

    private String cacheKey(String namespace, UUID ownerId, Object request) {
        try {
            byte[] source = (namespace + ':' + ownerId + ':' + objectMapper.writeValueAsString(request))
                    .getBytes(StandardCharsets.UTF_8);
            return namespace + ':' + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source));
        } catch (JsonProcessingException | NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Unable to create a cache key.", exception);
        }
    }
}
