package com.enterprise.knowledge.config;

import com.enterprise.knowledge.cache.CacheNames;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

@Configuration
@EnableCaching
public class RedisCacheConfiguration {

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper objectMapper,
                                   ApplicationProperties applicationProperties) {
        ObjectMapper redisObjectMapper = objectMapper.copy();
        redisObjectMapper.activateDefaultTyping(redisObjectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.EVERYTHING, JsonTypeInfo.As.PROPERTY);
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(redisObjectMapper);
        RedisSerializationContext.SerializationPair<Object> valueSerializer =
                RedisSerializationContext.SerializationPair.fromSerializer(serializer);
        org.springframework.data.redis.cache.RedisCacheConfiguration defaults =
                org.springframework.data.redis.cache.RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .serializeValuesWith(valueSerializer);
        ApplicationProperties.Cache cache = applicationProperties.cache();
        Map<String, org.springframework.data.redis.cache.RedisCacheConfiguration> configurations = Map.of(
                CacheNames.SEMANTIC_SEARCH, defaults.entryTtl(Duration.ofSeconds(cache.searchTtlSeconds())),
                CacheNames.CHAT, defaults.entryTtl(Duration.ofSeconds(cache.chatTtlSeconds())),
                CacheNames.SESSIONS, defaults.entryTtl(Duration.ofSeconds(cache.sessionTtlSeconds())));
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(configurations)
                .enableStatistics()
                .build();
    }
}
