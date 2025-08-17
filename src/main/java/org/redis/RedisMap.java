package org.redis;

import redis.clients.jedis.Jedis;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Простая реализация интерфейса Map<String, String> с использованием Redis через Jedis.
 */
public class RedisMap implements Map<String, String> {
    
    private final Jedis jedis;
    private final String namespace;

    /**
     * Создает новый экземпляр RedisMap.
     */
    public RedisMap(Jedis jedis, String namespace) {
        if (jedis == null) {
            throw new IllegalArgumentException("Jedis instance cannot be null");
        }
        if (namespace == null || namespace.trim().isEmpty()) {
            throw new IllegalArgumentException("Namespace cannot be null or empty");
        }
        
        this.jedis = jedis;
        this.namespace = namespace.trim();
    }

    @Override
    public int size() {
        long size = jedis.hlen(namespace);
        return Math.toIntExact(size);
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
        return jedis.hexists(namespace, (String) key);
    }

    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        return jedis.hvals(namespace).contains(value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        return jedis.hget(namespace, (String) key);
    }

    @Override
    public String put(String key, String value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        
        String old = jedis.hget(namespace, key);
        jedis.hset(namespace, key, value);
        return old;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        
        String old = jedis.hget(namespace, (String) key);
        jedis.hdel(namespace, (String) key);
        return old;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m != null && !m.isEmpty()) {
            Map<String, String> stringMap = new java.util.HashMap<>();
            for (Map.Entry<? extends String, ? extends String> entry : m.entrySet()) {
                if (entry.getKey() != null) {
                    stringMap.put(entry.getKey(), entry.getValue());
                }
            }
            jedis.hset(namespace, stringMap);
        }
    }

    @Override
    public void clear() {
        jedis.del(namespace);
    }

    @Override
    public Set<String> keySet() {
        return jedis.hkeys(namespace);
    }

    @Override
    public Collection<String> values() {
        return jedis.hvals(namespace);
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Map<String, String> all = jedis.hgetAll(namespace);
        return new HashSet<>(all.entrySet());
    }
}
