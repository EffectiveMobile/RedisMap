package org.redis.service;

import org.redis.exception.RedisOperationException;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.exceptions.JedisException;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class RedisMap implements Map<String, String>, AutoCloseable {

    private final Jedis jedis;
    private final String mapName;

    public RedisMap(String mapName) {
        if (mapName == null || mapName.trim().isEmpty()) {
            throw new IllegalArgumentException("Map name cannot be null or empty");
        }
        this.jedis = new Jedis("localhost", 6379);
        this.mapName = mapName;
    }

    @Override
    public int size() {
        try {
            return Math.toIntExact(jedis.hlen(mapName));
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to get size from Redis", e);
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
        try {
            return jedis.hexists(mapName, key.toString());
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to check key existence in Redis", e);
        }
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) {
            return false;
        }
        try {
            return values().contains(value.toString());
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to check value existence in Redis", e);
        }
    }

    @Override
    public String get(Object key) {
        try {
            return jedis.hget(mapName, key.toString());
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to get value from Redis", e);
        }
    }

    @Override
    public String put(String key, String value) {
        validateKeyValue(key, value);
        try {
            String oldValue = get(key);
            jedis.hset(mapName, key, value);
            return oldValue;
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to put value to Redis", e);
        }
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            return null;
        }
        try {
            String oldValue = get(key);
            if (oldValue != null) {
                jedis.hdel(mapName, key.toString());
            }
            return oldValue;
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to remove value from Redis", e);
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m == null) {
            throw new NullPointerException("Map cannot be null");
        }
        try {
            Map<String, String> validatedMap = m.entrySet().stream() // получаем сет значений
                    .filter(entry -> entry.getKey() != null && entry.getValue() != null) // фильтруем null ключи и значения
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)); // собираем обратно в мапу

            if (!validatedMap.isEmpty()) {
                jedis.hset(mapName, validatedMap); // если карта не пустая помещаем её в наш кеш
            }
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to put all values to Redis", e);
        }
    }

    @Override
    public void clear() {
        try {
            jedis.del(mapName);
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to clear map in Redis", e);
        }
    }

    @Override
    public Set<String> keySet() {
        try {
            return jedis.hkeys(mapName);
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to get keys from Redis", e);
        }
    }

    @Override
    public Collection<String> values() {
        try {
            return jedis.hvals(mapName);
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to get values from Redis", e);
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try {
            Map<String, String> map = jedis.hgetAll(mapName);
            return map.entrySet();
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to get entries from Redis", e);
        }
    }

    @Override
    public void close() {
        try {
            jedis.close();
        } catch (JedisException e) {
            throw new RedisOperationException("Failed to close Redis connection", e);
        }
    }

    private void validateKeyValue(String key, String value) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        if (value == null) {
            throw new NullPointerException("Value cannot be null");
        }
    }
}
