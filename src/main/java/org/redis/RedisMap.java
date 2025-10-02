package org.redis;

import org.jetbrains.annotations.NotNull;
import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String, String> {

    Jedis jedis = new Jedis("localhost", 6379);
    String key;

    public RedisMap(String key) {
        if (key != null) {
            this.key = key;
        }
    }

    @Override
    public int size() {
        return (int) jedis.hlen(key);
    }

    @Override
    public boolean isEmpty() {
        return jedis.hlen(key) == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        return jedis.hexists(this.key, (String) key);
    }

    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        return jedis.hvals(key).contains(value);
    }

    @Override
    public String get(Object objectKey) {
        if (!(objectKey instanceof String)) {
            return null;
        }
        return jedis.hget(key, (String) objectKey);
    }

    @Override
    public String put(String fieldKey, String value) {
        String oldValue = jedis.hget(key, fieldKey);

        if (jedis.hset(key, fieldKey, value) == 1) {
            return null;
        } else if (jedis.hset(key, fieldKey, value) == 0) {
            return oldValue;
        }
        throw new RuntimeException("Failed to set value");
    }

    @Override
    public String remove(Object objectKey) {
        return jedis.hdel(key, (String) objectKey) == 1 ? "" : jedis.hget(this.key, (String) objectKey);
    }

    @Override
    public void putAll(@NotNull Map<? extends String, ? extends String> m) {
        for (String key : m.keySet()) {
            put(key, m.get(key));
        }
    }

    @Override
    public void clear() {
        jedis.del(key);
    }

    @Override
    public @NotNull Set<String> keySet() {
        if (!jedis.hkeys(key).isEmpty()) {
            return jedis.hkeys(key);
        } else {
            return Set.of();
        }
    }

    @Override
    public @NotNull Collection<String> values() {
        if (!jedis.hvals(key).isEmpty()) {
            return jedis.hvals(key);
        }
        return List.of();
    }

    @Override
    public @NotNull Set<Entry<String, String>> entrySet() {
        if (!jedis.hgetAll(key).isEmpty()) {
            return jedis.hgetAll(key).entrySet();
        }
        return Set.of();
    }
}