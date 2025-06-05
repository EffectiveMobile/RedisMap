package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private static final String ALL_ALIAS = "*";

    private final JedisPool jedisPool;
    private final String keyPrefix;

    public RedisMap(JedisPool jedisPool, String keyPrefix) {
        this.jedisPool = jedisPool;
        this.keyPrefix = keyPrefix;
    }

    @Override
    public int size() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            return keys.size();
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.exists(keyPrefix + key);
        }
    }

    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            for (String key : keys) {
                String redisValue = jedis.get(key);
                if (Objects.equals(value, redisValue)) {
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(keyPrefix + key);
        }
    }

    @Override
    public String put(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            String fullKey = keyPrefix + key;
            String oldValue = jedis.get(fullKey);
            jedis.set(fullKey, value);
            return oldValue;
        }
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            String fullKey = keyPrefix + key;
            String oldValue = jedis.get(fullKey);
            jedis.del(fullKey);
            return oldValue;
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m == null || m.isEmpty()) {
            return;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
                jedis.set(keyPrefix + entry.getKey(), entry.getValue());
            }
        }
    }

    @Override
    public void clear() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            if (!keys.isEmpty()) {
                jedis.del(keys.toArray(new String[0]));
            }
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            Set<String> result = new HashSet<>();
            for (String key : keys) {
                result.add(key.substring(keyPrefix.length()));
            }
            return result;
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            List<String> values = new ArrayList<>();
            for (String key : keys) {
                String value = jedis.get(key);
                if (value != null) {
                    values.add(value);
                }
            }
            return values;
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            Set<Entry<String, String>> entrySet = new HashSet<>();
            for (String fullKey : keys) {
                String key = fullKey.substring(keyPrefix.length());
                String value = jedis.get(fullKey);
                if (value != null) {
                    entrySet.add(new AbstractMap.SimpleEntry<>(key, value));
                }
            }
            return entrySet;
        }
    }
}
