package com.enterprise.knowledge.cache;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
public class SessionCacheService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionCacheService.class);
    private final CacheManager cacheManager;

    public SessionCacheService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void store(UserSession session) {
        try {
            getCache().put(session.userId().toString(), session);
        } catch (RuntimeException exception) {
            LOGGER.warn("Session cache write failed for user {}.", session.userId(), exception);
        }
    }

    public Optional<UserSession> find(UUID userId) {
        try {
            Cache.ValueWrapper value = getCache().get(userId.toString());
            return value == null ? Optional.empty() : Optional.of((UserSession) value.get());
        } catch (RuntimeException exception) {
            LOGGER.warn("Session cache read failed for user {}.", userId, exception);
            return Optional.empty();
        }
    }

    private Cache getCache() {
        Cache cache = cacheManager.getCache(CacheNames.SESSIONS);
        if (cache == null) {
            throw new IllegalStateException("The sessions cache is not configured.");
        }
        return cache;
    }
}
