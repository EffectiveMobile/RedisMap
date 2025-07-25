package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String, String> {
    private final JedisPool jedisPool;
    private final String field;

    public RedisMap(String filed) {
        this.field = filed;
        this.jedisPool = new JedisPool();
    }


    @Override
    public int size() {
        try (Jedis jedis = jedisPool.getResource()) {
            return Math.toIntExact(jedis.hlen(field));
        }
    }

    @Override
    public boolean isEmpty() {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hlen(field) == 0;
        }

    }

    @Override
    public boolean containsKey(Object key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hexists(field, key.toString());
        }
    }

    @Override
    public boolean containsValue(Object value) {
        try (Jedis jedis = jedisPool.getResource()) {
              Collection<String> values = jedis.hvals("field");
                 return values.contains(value.toString());
        }
    }

    @Override
    public String get(Object key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hget(field, key.toString());
        }
    }

    @Override
    public String put(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
           return String.valueOf(jedis.hset(field, key, value));
        }
    }

    @Override
    public String remove(Object key) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.hdel(field, key.toString());
            return "";
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        try (Jedis jedis = jedisPool.getResource()) {
            m.keySet().forEach(key -> jedis.hset(field, key, m.get(key)));
        }

    }

    @Override
    public void clear() {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.flushAll();
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hkeys(field);
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hvals(field);
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.hgetAll(field).entrySet();
        }
    }
}
