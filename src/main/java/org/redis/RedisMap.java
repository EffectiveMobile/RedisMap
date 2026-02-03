package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.*;
import java.util.stream.Collectors;

public class RedisMap implements Map<String, String> {

    private final JedisPool pool;
    private final String redisHashKey;

    public RedisMap(JedisPool pool, String mapName) {
        Objects.requireNonNull(pool, "JedisPool пустой");
        Objects.requireNonNull(mapName, "mapName пустое");
        this.pool = pool;
        this.redisHashKey = "map:" + mapName;
    }

    @Override
    public int size() {
        try (Jedis jedis = pool.getResource()) {
            long len = jedis.hlen(redisHashKey);
            return (int) len;
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) {
            return false;
        }
        try (Jedis jedis = pool.getResource()) {
            return jedis.hexists(redisHashKey, key.toString());
        }
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) {
            return false;
        }
        try (Jedis jedis = pool.getResource()) {
            List<String> values = jedis.hvals(redisHashKey);
            return values.contains(value.toString());
        }
    }

    @Override
    public String get(Object key) {
        if (key == null) {
            return null;
        }
        try (Jedis jedis = pool.getResource()) {
            return jedis.hget(redisHashKey, key.toString());
        }
    }

    @Override
    public String put(String key, String value) {
        Objects.requireNonNull(key, "Пустой ключ");
        Objects.requireNonNull(key, "Пустое значение");
        try (Jedis jedis = pool.getResource()) {
            String prev = jedis.hget(redisHashKey, key);
            jedis.hset(redisHashKey, key, value);
            return prev;
        }
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            return null;
        }
        try (Jedis jedis = pool.getResource()) {
            String prev = jedis.hget(redisHashKey, key.toString());
            jedis.hdel(redisHashKey, key.toString());
            return prev;
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m == null || m.isEmpty()) {
            return;
        }
        try (Jedis jedis = pool.getResource()) {
            Map<String, String> toStore = new HashMap<>();
            for (Entry<? extends String, ? extends String> e : m.entrySet()) {
                if (e.getKey() == null) {
                    throw new NullPointerException("Словарь содержит пустой ключ");
                }
                toStore.put(e.getKey(), e.getValue());
            }
            jedis.hset(redisHashKey, toStore);
        }
    }

    @Override
    public void clear() {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(redisHashKey);
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = pool.getResource()) {
            return new HashSet<>(jedis.hkeys(redisHashKey));
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = pool.getResource()) {
            return new ArrayList<>(jedis.hvals(redisHashKey));
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = pool.getResource()) {
            Map<String, String> all = jedis.hgetAll(redisHashKey);
            return all.entrySet().stream()
                    .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue()))
                    .collect(Collectors.toUnmodifiableSet());
        }
    }

}
