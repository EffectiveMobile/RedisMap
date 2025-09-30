package org.redis;

import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String, String> {
    private final Jedis jedis;
    private final String mapKey;

    public RedisMap(Jedis jedis, String mapKey) {
        this.jedis = jedis;
        this.mapKey = mapKey;
    }

    /**
     * @return
     */
    @Override
    public int size() {
        return 0;
    }

    /**
     * @return
     */
    @Override
    public boolean isEmpty() {
        return false;
    }

    /**
     * @param key key whose presence in this map is to be tested
     * @return
     */
    @Override
    public boolean containsKey(Object key) {
        return false;
    }

    /**
     * @param value value whose presence in this map is to be tested
     * @return
     */
    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    /**
     * @param key the key whose associated value is to be returned
     * @return
     */
    @Override
    public String get(Object key) {
        return "";
    }

    /**
     * @param key
     * @param value
     * @return
     */
    @Override
    public String put(String key, String value) {
        return "";
    }

    /**
     * @param key key whose mapping is to be removed from the map
     * @return
     */
    @Override
    public String remove(Object key) {
        return "";
    }

    /**
     * @param m
     */
    @Override
    public void putAll(Map<? extends String, ? extends String> m) {

    }

    /**
     *
     */
    @Override
    public void clear() {

    }

    /**
     * @return
     */
    @Override
    public Set<String> keySet() {
        return Set.of();
    }

    /**
     * @return
     */
    @Override
    public Collection<String> values() {
        return List.of();
    }

    /**
     * @return
     */
    @Override
    public Set<Entry<String, String>> entrySet() {
        return Set.of();
    }
}
