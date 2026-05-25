package org.redis;

import redis.clients.jedis.Jedis;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class RedisMap extends AbstractMap <String, String> {
    private static final String PREFIX = "redis-map:";

    private final Jedis jedis;

    public RedisMap(Jedis jedis) {
        this.jedis = jedis;
    }

    private String buildKey(Object key) {
        return PREFIX + key;
    }


    @Override
    public String put(String key, String value) {

        String redisKey = buildKey(key);

        String oldValue = jedis.get(redisKey);

        jedis.set(redisKey, value);

        return oldValue;
    }

    @Override
    public String get(Object key) {
        return jedis.get(buildKey(key));
    }

    @Override
    public String remove(Object key) {

        String redisKey = buildKey(key);

        String oldValue = jedis.get(redisKey);

        jedis.del(redisKey);

        return oldValue;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.exists(buildKey(key));
    }

    @Override
    public int size() {
        return jedis.keys(PREFIX + "*").size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void clear() {

        Set<String> keys = jedis.keys(PREFIX + "*");

        if (!keys.isEmpty()) {
            jedis.del(keys.toArray(new String[0]));
        }
    }

    @Override
    public Set<String> keySet() {

        Set<String> keys = jedis.keys(PREFIX + "*");

        return keys.stream()
                .map(key -> key.replace(PREFIX, ""))
                .collect(Collectors.toSet());
    }

    @Override
    public Collection<String> values() {

        return keySet().stream()
                .map(this::get)
                .toList();
    }

    @Override
    public Set<Entry<String, String>> entrySet() {

        return keySet().stream()
                .map(key -> Map.entry(key, get(key)))
                .collect(Collectors.toSet());
    }

}
