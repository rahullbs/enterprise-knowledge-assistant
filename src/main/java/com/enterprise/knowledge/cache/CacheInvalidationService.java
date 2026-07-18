package com.enterprise.knowledge.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class CacheInvalidationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CacheInvalidationService.class);
    private final CacheManager cacheManager;

    public CacheInvalidationService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void invalidateRetrievalCaches() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    invalidateRetrievalCachesImmediately();
                }
            });
            return;
        }
        invalidateRetrievalCachesImmediately();
    }

    private void invalidateRetrievalCachesImmediately() {
        invalidate(CacheNames.SEMANTIC_SEARCH);
        invalidate(CacheNames.CHAT);
    }

    private void invalidate(String cacheName) {
        try {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        } catch (RuntimeException exception) {
            LOGGER.warn("Cache invalidation failed for {}.", cacheName, exception);
        }
    }
}
