package org.redis.service;

import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String, String>, AutoCloseable {

    private final Jedis jedis;
    private final String mapName;

    public RedisMap(String mapName) {
        this.jedis = new Jedis("localhost", 6379);
        this.mapName = mapName;
    }

    @Override
    public int size() {
        return (int) jedis.hlen(mapName);
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.hexists(mapName, key.toString());
    }

    @Override
    public boolean containsValue(Object value) {
        return values().contains(value);
    }

    @Override
    public String get(Object key) {
        return jedis.hget(mapName, key.toString());
    }

    @Override
    public String put(String key, String value) {
        String oldValue = get(key);
        jedis.hset(mapName, key, value);
        return oldValue;  // странная логика, получаем старое значение, обновляем карту новым, а затем возвращаем старое значение
    }

    @Override
    public String remove(Object key) {
        String oldValue = get(key);
        jedis.hdel(mapName, (String) key);  // то же самое что и в put
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        m.forEach(this::put);
    }

    @Override
    public void clear() {
        jedis.del(mapName);
    }

    @Override
    public Set<String> keySet() {
        return jedis.hkeys(mapName);
    }

    @Override
    public Collection<String> values() {
        return jedis.hvals(mapName);
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Map<String, String> map = jedis.hgetAll(mapName);
        return map.entrySet();
    }

    @Override
    public void close() throws Exception {
        jedis.close();
    }
}
