package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.*;

public class RedisMap implements Map<String, String>, AutoCloseable {

    private final JedisPool pool;
    private final String redisKey;

    public RedisMap(JedisPool pool, String redisKey) {
        Objects.requireNonNull(pool, "JedisPool не должен быть null");
        Objects.requireNonNull(redisKey, "redisKey не должен быть null");
        this.pool = pool;
        this.redisKey = redisKey;
    }

    private void requireNonNullKey(Object key) {
        if (key == null) {
            throw new NullPointerException("null ключи не поддерживаются");
        }
    }

    private void requireNonNullValue(Object value) {
        if (value == null) {
            throw new NullPointerException("null значения не поддерживаются");
        }
    }

    @Override
    public void close() {
        pool.close();
    }

    @Override
    public int size() {
        try (Jedis jedis = pool.getResource()) {
            Long l = jedis.hlen(redisKey);
            return l.intValue();
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        requireNonNullKey(key);
        try (Jedis jedis = pool.getResource()) {
            return jedis.hexists(redisKey, key.toString());
        }
    }

    @Override
    public boolean containsValue(Object value) {
        requireNonNullValue(value);
        try (Jedis jedis = pool.getResource()) {
            List<String> values = jedis.hvals(redisKey);
            return values.contains(value.toString());
        }
    }

    @Override
    public String get(Object key) {
        requireNonNullKey(key);
        try (Jedis jedis = pool.getResource()) {
            return jedis.hget(redisKey, key.toString());
        }
    }

    @Override
    public String put(String key, String value) {
        requireNonNullKey(key);
        requireNonNullValue(value);
        try (Jedis jedis = pool.getResource()) {
            String previous = jedis.hget(redisKey, key.toString());
            jedis.hset(redisKey, key, value);
            return previous;
        }
    }

    @Override
    public String remove(Object key) {
        requireNonNullKey(key);
        try (Jedis jedis = pool.getResource()) {
            String previous = jedis.hget(redisKey, key.toString());
            jedis.hdel(redisKey, key.toString());
            return previous;
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        Objects.requireNonNull(m, "map не должна быть null");
        if (m.isEmpty()) return;
        Map<String, String> toSet = new HashMap<>();
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            if (entry.getKey() == null) throw new NullPointerException("null ключи не поддерживаются");
            if (entry.getValue() == null) throw new NullPointerException("null значения не поддерживаются");
            toSet.put(entry.getKey(), entry.getValue());
        }
        try (Jedis jedis = pool.getResource()) {
            jedis.hmset(redisKey, toSet);
        }

    }

    @Override
    public void clear() {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(redisKey);
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = pool.getResource()) {
            return new HashSet<>(jedis.hkeys(redisKey));
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = pool.getResource()) {
            return new ArrayList<>(jedis.hvals(redisKey));
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = pool.getResource()) {
            Map<String, String> all = jedis.hgetAll(redisKey);
            Set<Entry<String, String>> entries = new HashSet<>();
            for (Map.Entry<String, String> entry : all.entrySet()) {
                entries.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            }
            return entries;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Map)) return false;
        Map<?, ?> other = (Map<?, ?>) o;
        try (Jedis jedis = pool.getResource()) {
            Map<String, String> all = jedis.hgetAll(redisKey);
            return all.equals(other);
        }
    }

    @Override
    public int hashCode() {
        try (Jedis j = pool.getResource()) {
            Map<String, String> all = j.hgetAll(redisKey);
            return all.hashCode();
        }
    }
}
