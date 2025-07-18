package org.redis.service;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String,String> {

    private final RedisService redisService;
    private final String mapKey;

    public RedisMap(RedisService redisService, String mapKey) {
        this.redisService = redisService;
        this.mapKey = mapKey;
    }

    @Override
    public int size() {
        return redisService.getHashFindByKey(mapKey).size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return redisService.hashFieldExists(mapKey, key.toString());
    }

    @Override
    public boolean containsValue(Object value) {
        return redisService.getHashFindByKey(mapKey).containsValue(value.toString());
    }

    @Override
    public String get(Object key) {
        return redisService.getHashFindByKey(mapKey).get(key.toString());
    }

    @Override
    public String put(String key, String value) {
        redisService.createHash(mapKey, key, value);
        return value;
    }

    @Override
    public String remove(Object key) {
        String value = get(key);
        if (value != null) {
            redisService.deleteHashField(mapKey, key.toString());
        }
        return value;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        m.forEach((k, v) -> redisService.createHash(mapKey, k, v));
    }

    @Override
    public void clear() {
        redisService.deleteKey(mapKey);
    }

    @Override
    public Set<String> keySet() {
        return redisService.getHashFindByKey(mapKey).keySet();
    }

    @Override
    public Collection<String> values() {
        return redisService.getHashFindByKey(mapKey).values();
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        return redisService.getHashFindByKey(mapKey).entrySet();
    }
}
