package org.redis;

import redis.clients.jedis.Jedis;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class RedisMap implements Map<String, String> {

    private final Jedis jedis;

    public RedisMap(Jedis jedis) {

        this.jedis = jedis;
    }

    @Override
    public int size() {

        long size = jedis.dbSize();
        return Math.toIntExact(size);
    }

    @Override
    public boolean isEmpty() {

        if (size() == 0) {
            return true;
        }

        return false;
    }

    @Override
    public boolean containsKey(Object key) {

        return jedis.exists(String.valueOf(key));
    }

    @Override
    public boolean containsValue(Object value) {

        for (String k : jedis.keys("*")) {
            if (Objects.equals(jedis.get(k), value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        return jedis.get(String.valueOf(key));
    }

    @Override
    public String put(String key, String value) {

        String oldValue = jedis.get(key);
        jedis.set(key, value);
        return oldValue;
    }

    @Override
    public String remove(Object key) {

        String oldValue = jedis.get((String) key);
        jedis.del(String.valueOf(key));
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            jedis.set(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clear() {

        jedis.flushDB();
    }

    @Override
    public Set<String> keySet() {

        return jedis.keys("*");
    }

    @Override
    public Collection<String> values() {

        List<String> values = new ArrayList<>();
        for (String key : keySet()) {
            values.add(jedis.get(key));
        }
        return values;
    }

    @Override
    public Set<Entry<String, String>> entrySet() {

        Set<Entry<String, String>> entries = new HashSet<>();
        for (String key : keySet()) {
            entries.add(new AbstractMap.SimpleEntry<>(key, jedis.get(key)));
        }

        return entries;
    }
}