package org.redis;

import redis.clients.jedis.Jedis;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private final Jedis jedis;
    private final String key;

    public RedisMap(String key) {
        this.jedis = new Jedis("localhost", 6379);
        this.key = key + ":";
    }

    private String key(String k) {
        return key + k;
    }
    @Override
    public int size() {
        return (int) jedis.keys(key + "*").size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.exists(key(key.toString()));
    }

    @Override
    public boolean containsValue(Object value) {
        return values().contains(value);
    }

    @Override
    public String get(Object key) {
        return jedis.get(key(key.toString()));
    }

    @Override
    public String put(String key, String value) {
        return jedis.set(key(key), value);
    }

    @Override
    public String remove(Object key) {
        String oldValue = jedis.get(key(key.toString()));
        jedis.del(key(key.toString()));
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clear() {
        Set<String> keys = jedis.keys(key + "*");
        if (!keys.isEmpty()) {
            jedis.del(keys.toArray(new String[0]));
        }
    }

    @Override
    public Set<String> keySet() {
        Set<String> keys = jedis.keys(key + "*");
        Set<String> keySet = new HashSet<String>();
        for (String k : keys) {
            keySet.add(k.replace(key, ""));
        }
        return keySet;
    }

    @Override
    public Collection<String> values() {
        List<String> values = new ArrayList<>();
        for (String k : keySet()) {
            values.add(jedis.get(key(k)));
        }
        return values;
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Set<Entry<String, String>> entries = new HashSet<>();
        for (String k : keySet()) {
            entries.add(new AbstractMap.SimpleEntry<>(k, jedis.get(key(k))));
        }
        return entries;
    }
}
