package org.redis;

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
        if (!jedis.exists(key)) {
            jedis.del(key);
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
        return jedis.hexists(this.key, (String) key);
    }

    @Override
    public boolean containsValue(Object value) {
        return jedis.hvals(key).contains(value);
    }

    @Override
    public String get(Object objectKey) {
        return jedis.hget(key, (String) objectKey);
    }

    @Override
    public String put(String fieldKey, String value) {
        if (jedis.hset(key, fieldKey, value) == 1) {
            return value;
        }
        if (jedis.hset(key, fieldKey, value) == 0) {
            if (jedis.hget(key, fieldKey).equals(value)) {
                return value;
            } else {
                return jedis.hget(key, fieldKey);
            }
        }
        return "";
    }

    @Override
    public String remove(Object objectKey) {
        return jedis.hdel(key, (String) objectKey) == 1 ? "" : jedis.hget(this.key, (String) objectKey);
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (String key : m.keySet()) {
            put(key, m.get(key));
        }
    }

    @Override
    public void clear() {
        jedis.del(key);
    }

    @Override
    public Set<String> keySet() {
        if (!jedis.hkeys(key).isEmpty()) {
            return jedis.hkeys(key);
        } else {
            return Set.of();
        }
    }

    @Override
    public Collection<String> values() {
        if (!jedis.hvals(key).isEmpty()) {
            return jedis.hvals(key);
        }
        return List.of();
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        if (!jedis.hgetAll(key).isEmpty()) {
            return jedis.hgetAll(key).entrySet();
        }
        return Set.of();
    }
}
