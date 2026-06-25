package com.cloudys.requirement.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

@Service
public class RedisCacheService {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheService.class);
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String host;
    private final int port;
    private final int timeoutMs;
    private final int ttlSeconds;
    private final String keyPrefix;
    private JedisPool jedisPool;
    private boolean available;

    public RedisCacheService(ObjectMapper objectMapper,
                             @Value("${cloudys.cache.redis.enabled:false}") boolean enabled,
                             @Value("${cloudys.cache.redis.host:localhost}") String host,
                             @Value("${cloudys.cache.redis.port:6379}") int port,
                             @Value("${cloudys.cache.redis.timeout-ms:2000}") int timeoutMs,
                             @Value("${cloudys.cache.redis.ttl-seconds:60}") int ttlSeconds,
                             @Value("${cloudys.cache.redis.key-prefix:requirement-service}") String keyPrefix) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.host = host;
        this.port = port;
        this.timeoutMs = timeoutMs;
        this.ttlSeconds = ttlSeconds;
        this.keyPrefix = keyPrefix;
    }

    @PostConstruct
    void start() {
        if (!enabled) {
            return;
        }
        try {
            GenericObjectPoolConfig<Jedis> poolConfig = new GenericObjectPoolConfig<>();
            poolConfig.setMaxTotal(16);
            poolConfig.setMaxIdle(4);
            poolConfig.setMinIdle(1);
            jedisPool = new JedisPool(poolConfig, host, port, timeoutMs);
            try (Jedis jedis = jedisPool.getResource()) {
                jedis.ping();
            }
            available = true;
            log.info("redis_cache_enabled host={} port={} ttlSeconds={}", host, port, ttlSeconds);
        } catch (Exception ex) {
            available = false;
            closePool();
            log.warn("redis_cache_unavailable host={} port={} reason={}", host, port, ex.getMessage());
        }
    }

    @PreDestroy
    void stop() {
        closePool();
    }

    public Map<String, Object> getOrLoad(String key, Supplier<Map<String, Object>> loader) {
        Optional<Map<String, Object>> cached = getMap(key);
        if (cached.isPresent()) {
            return cached.get();
        }
        Map<String, Object> loaded = loader.get();
        putMap(key, loaded);
        return loaded;
    }

    public Optional<Map<String, Object>> getMap(String key) {
        if (!available) {
            return Optional.empty();
        }
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(fullKey(key));
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(value, MAP_TYPE));
        } catch (Exception ex) {
            log.warn("redis_cache_get_failed key={} reason={}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    public void putMap(String key, Map<String, Object> value) {
        if (!available) {
            return;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.setex(fullKey(key), ttlSeconds, objectMapper.writeValueAsString(value));
        } catch (Exception ex) {
            log.warn("redis_cache_put_failed key={} reason={}", key, ex.getMessage());
        }
    }

    public void evictPrefixes(String... prefixes) {
        if (!available) {
            return;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            for (String prefix : prefixes) {
                deleteByPattern(jedis, fullKey(prefix + "*"));
            }
        } catch (Exception ex) {
            log.warn("redis_cache_evict_failed reason={}", ex.getMessage());
        }
    }

    private void deleteByPattern(Jedis jedis, String pattern) {
        String cursor = ScanParams.SCAN_POINTER_START;
        ScanParams params = new ScanParams().match(pattern).count(100);
        do {
            ScanResult<String> result = jedis.scan(cursor, params);
            List<String> keys = new ArrayList<>(result.getResult());
            if (!keys.isEmpty()) {
                jedis.del(keys.toArray(String[]::new));
            }
            cursor = result.getCursor();
        } while (!ScanParams.SCAN_POINTER_START.equals(cursor));
    }

    private String fullKey(String key) {
        return "cloudys:" + keyPrefix + ":" + key;
    }

    private void closePool() {
        if (jedisPool != null) {
            jedisPool.close();
            jedisPool = null;
        }
    }
}
