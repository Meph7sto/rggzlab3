package com.cloudys.lab2.redis;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public final class RedisJedisDemo {

    private RedisJedisDemo() {
    }

    public static void main(String[] args) {
        RedisSettings settings = RedisSettings.fromEnvironment();
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(20);
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(2);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestWhileIdle(true);

        try (JedisPool jedisPool = createPool(poolConfig, settings);
             Jedis jedis = jedisPool.getResource()) {
            System.out.println("PING: " + jedis.ping());
            runDataTypeDemo(jedis);
            System.out.println("Redis/Jedis demo completed.");
        }
    }

    private static JedisPool createPool(JedisPoolConfig poolConfig, RedisSettings settings) {
        if (settings.password().isBlank()) {
            return new JedisPool(poolConfig, settings.host(), settings.port(), settings.timeoutMillis());
        }
        return new JedisPool(poolConfig, settings.host(), settings.port(), settings.timeoutMillis(), settings.password());
    }

    private static void runDataTypeDemo(Jedis jedis) {
        String prefix = "cloudys:lab2:" + Instant.now().toEpochMilli();
        String sessionKey = prefix + ":string:session";
        String productKey = prefix + ":hash:product:1001";
        String todoKey = prefix + ":list:todo";
        String tagKey = prefix + ":set:tags";
        String leaderboardKey = prefix + ":zset:leaderboard";

        jedis.setex(sessionKey, 300, "active");
        System.out.println("String GET " + sessionKey + " = " + jedis.get(sessionKey));

        jedis.hset(productKey, Map.of(
                "name", "cloudys-project",
                "owner", "admin",
                "status", "active"
        ));
        System.out.println("Hash HGETALL " + productKey + " = " + jedis.hgetAll(productKey));

        jedis.rpush(todoKey, "create-project", "create-requirement", "run-k6-test");
        List<String> todos = jedis.lrange(todoKey, 0, -1);
        System.out.println("List LRANGE " + todoKey + " = " + todos);

        jedis.sadd(tagKey, "spring-cloud", "nginx", "redis", "prometheus", "redis");
        Set<String> tags = jedis.smembers(tagKey);
        System.out.println("Set SMEMBERS " + tagKey + " = " + tags);

        jedis.zadd(leaderboardKey, 96.5, "round-robin");
        jedis.zadd(leaderboardKey, 98.0, "least-conn");
        jedis.zadd(leaderboardKey, 97.2, "ip-hash");
        List<String> algorithms = jedis.zrevrange(leaderboardKey, 0, -1);
        System.out.println("SortedSet ZREVRANGE " + leaderboardKey + " = " + algorithms);
        for (String algorithm : algorithms) {
            System.out.println("  " + algorithm + " score=" + jedis.zscore(leaderboardKey, algorithm));
        }

        jedis.expire(productKey, 300);
        jedis.expire(todoKey, 300);
        jedis.expire(tagKey, 300);
        jedis.expire(leaderboardKey, 300);
    }

    private record RedisSettings(String host, int port, String password, int timeoutMillis) {

        private static RedisSettings fromEnvironment() {
            return new RedisSettings(
                    env("REDIS_HOST", "127.0.0.1"),
                    parseInt(env("REDIS_PORT", "6379")),
                    env("REDIS_PASSWORD", "redis123"),
                    parseInt(env("REDIS_TIMEOUT_MILLIS", "5000"))
            );
        }

        private static String env(String name, String defaultValue) {
            String value = System.getenv(name);
            return value == null || value.isBlank() ? defaultValue : value;
        }

        private static int parseInt(String value) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid integer value: " + value, ex);
            }
        }
    }
}
