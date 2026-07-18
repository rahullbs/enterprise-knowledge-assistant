package com.enterprise.knowledge.metrics;

import com.enterprise.knowledge.cache.CacheNames;
import io.micrometer.core.instrument.FunctionCounter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import java.util.List;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.CacheStatistics;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.stereotype.Component;

@Component
public class CacheMetricsBinder implements MeterBinder {

    private final CacheManager cacheManager;

    public CacheMetricsBinder(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Override
    public void bindTo(MeterRegistry registry) {
        for (String cacheName : List.of(CacheNames.SEMANTIC_SEARCH, CacheNames.CHAT, CacheNames.SESSIONS)) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof RedisCache redisCache) {
                CacheStatistics statistics = redisCache.getStatistics();
                FunctionCounter.builder("knowledge.cache.hits", statistics, CacheStatistics::getHits)
                        .tag("cache", cacheName)
                        .register(registry);
                FunctionCounter.builder("knowledge.cache.misses", statistics, CacheStatistics::getMisses)
                        .tag("cache", cacheName)
                        .register(registry);
                Gauge.builder("knowledge.cache.hit.ratio", statistics,
                                value -> value.getGets() == 0 ? 1.0 : (double) value.getHits() / value.getGets())
                        .tag("cache", cacheName)
                        .register(registry);
            }
        }
    }
}
