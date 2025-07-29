package org.redis.service;

import redis.clients.jedis.JedisPooled;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private final JedisPooled jedis;

    private final String redisKey;

    public RedisMap(String keyMap) {
        jedis = new JedisProducer().getJedis();
        this.redisKey = keyMap;
    }

    public RedisMap(JedisPooled jedis, String keyMap) {
        this.jedis = jedis;
        this.redisKey = keyMap;
    }

    @Override
    public int size() {
        return (int) jedis.hlen(redisKey);
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.hexists(redisKey, key.toString());
    }

    @Override
    public boolean containsValue(Object value) {
        return jedis.hvals(redisKey).contains(value.toString());
    }

    @Override
    public String get(Object key) {
        return jedis.hget(redisKey, key.toString());
    }

    @Override
    public String put(String key, String value) {
        String previous = get(key);
        jedis.hset(redisKey, key, value);
        return previous;
    }

    @Override
    public String remove(Object key) {
        String previous = get(key);
        if (previous != null) {
            jedis.hdel(redisKey, key.toString());
        }
        return previous;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        Map<String, String> tempMap = new HashMap<>(m);
        jedis.hset(redisKey, tempMap);
    }

    @Override
    public void clear() {
        jedis.del(redisKey);
    }

    @Override
    public Set<String> keySet() {
        return new HashSet<>(jedis.hkeys(redisKey));
    }

    @Override
    public Collection<String> values() {
        return new ArrayList<>(jedis.hvals(redisKey));
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        return jedis.hgetAll(redisKey).entrySet();
    }

}
