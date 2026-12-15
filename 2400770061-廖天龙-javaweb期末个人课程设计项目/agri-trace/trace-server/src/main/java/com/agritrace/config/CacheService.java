package com.agritrace.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 统一缓存门面。
 * <p>
 * 优先使用 Redis；当 Redis 不可用（未启动/网络异常）时自动降级为进程内缓存，
 * 保证演示环境即使没有 Redis 也能正常运行（缓存只影响性能，不影响正确性）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheService {

    private final ObjectProvider<StringRedisTemplate> redisProvider;
    private final ObjectMapper objectMapper;

    @Value("${agri.cache.enabled:true}")
    private boolean enabled;

    /** 本地降级缓存 */
    private final Map<String, LocalEntry> localCache = new ConcurrentHashMap<>();

    public <T> T get(String key, Class<T> type) {
        if (!enabled) {
            return null;
        }
        StringRedisTemplate redis = redisProvider.getIfAvailable();
        if (redis != null) {
            try {
                String json = redis.opsForValue().get(key);
                return json == null ? null : objectMapper.readValue(json, type);
            } catch (Exception e) {
                log.debug("Redis 读取失败，降级本地缓存: {}", e.getMessage());
            }
        }
        LocalEntry entry = localCache.get(key);
        if (entry == null || entry.expireAt < System.currentTimeMillis()) {
            localCache.remove(key);
            return null;
        }
        try {
            return objectMapper.readValue(entry.json, type);
        } catch (Exception e) {
            return null;
        }
    }

    public void put(String key, Object value, long ttlSeconds) {
        if (!enabled || value == null) {
            return;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            log.warn("缓存序列化失败: {}", e.getMessage());
            return;
        }
        StringRedisTemplate redis = redisProvider.getIfAvailable();
        if (redis != null) {
            try {
                redis.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
                return;
            } catch (Exception e) {
                log.debug("Redis 写入失败，降级本地缓存: {}", e.getMessage());
            }
        }
        localCache.put(key, new LocalEntry(json, System.currentTimeMillis() + ttlSeconds * 1000));
    }

    public void evict(String key) {
        localCache.remove(key);
        StringRedisTemplate redis = redisProvider.getIfAvailable();
        if (redis != null) {
            try {
                redis.delete(key);
            } catch (Exception e) {
                log.debug("Redis 删除失败: {}", e.getMessage());
            }
        }
    }

    private record LocalEntry(String json, long expireAt) {
    }
}
