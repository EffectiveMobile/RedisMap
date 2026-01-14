package org.redis;

import redis.clients.jedis.Jedis;

import java.util.*;

public class RedisMap implements Map<String, String> {
    private final Jedis jedis;


    public RedisMap() {
        this.jedis = new Jedis("localhost", 6379);
    }

    @Override
    public int size() {
        return Math.toIntExact(jedis.dbSize());
    }

    @Override
    public boolean isEmpty() {
        return jedis.dbSize() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.exists(key.toString());
    }

    @Override
    public boolean containsValue(Object value) {
        if (isEmpty()){
            return false;
        }
        Set<String> keys = jedis.keys("*");

        List<String> values = jedis.mget(keys.toArray(new String[0]));

        return  values.stream().anyMatch(listValue -> listValue.equals(value));
    }

    @Override
    public String get(Object key) {
        return jedis.get(key.toString());
    }

    @Override
    public String put(String key, String value) {
        String old = jedis.get(key);
        jedis.set(key, value);
        return old;
    }

    @Override
    public String remove(Object key) {
        String old = jedis.get(key.toString());
        jedis.del(key.toString());
        return old;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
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
        return jedis.mget(keySet().toArray(new String[0]));
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Set<String> keys = keySet();
        List<String> values = (List<String>) values();

        Iterator<String> keyIt = keys.iterator();
        Iterator<String> valueIt = values.iterator();

        Set<Entry<String, String>> entries = new HashSet<>();

        while (keyIt.hasNext()) {
            entries.add(Map.entry(keyIt.next(), valueIt.next()));
        }
        return entries;
    }
}
