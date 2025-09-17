package org.redis;

import com.google.gson.Gson;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MapRedisImpl <K,V> implements Map<K,V> {
    private final JedisConfig jedisConfig;
    private final JedisPool jedisPool;
    private final Gson gson;
    private final Class<V> valueType;
    private final Class<K> keyType;
    private String cursor = ScanParams.SCAN_POINTER_START;
    private final ScanParams scanParams = new ScanParams().count(100);

    public MapRedisImpl(Class<K> keyType, Class<V> valueType) {
        jedisConfig = new JedisConfig();
        jedisPool = jedisConfig.getJedisPool();
        gson = new Gson();
        this.valueType = valueType;
        this.keyType = keyType;
    }

    private Jedis getJedis() {
        return jedisPool.getResource();
    }

    @Override
    public int size() {
        try (Jedis jedis = getJedis()) {
            return (int)jedis.dbSize();
        }
    }

    @Override
    public boolean isEmpty() {
        try (Jedis jedis = getJedis()) {
            return jedis.dbSize() == 0;
        }
    }

    @Override
    public boolean containsKey(Object key) {
        try (Jedis jedis = getJedis()) {
            return jedis.exists(gson.toJson(key));
        }
    }

    @Override
    public boolean containsValue(Object value) {
        try (Jedis jedis = getJedis()) {
            do {
                ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
                List<String> keys = scanResult.getResult();
                for (String key : keys) {
                    String valueRedis = jedis.get(key);
                    if (valueRedis != null && gson.fromJson(valueRedis, valueType).equals(value)) {
                        return true;
                    }
                }
                cursor = scanResult.getCursor();
            } while (!cursor.equals(ScanParams.SCAN_POINTER_START));
        }
        return false;
    }

    @Override
    public V get(Object key) {
        try(Jedis jedis = getJedis()) {
            String value = jedis.get(gson.toJson(key));
            return value == null? null: gson.fromJson(value, valueType);
        }
    }

    @Override
    public V put(K key, V value) {
        try(Jedis jedis = getJedis()) {
            jedis.set(gson.toJson(key), gson.toJson(value));
            return gson.fromJson(jedis.get(gson.toJson(key)), valueType);
        }
    }

    @Override
    public V remove(Object key) {
        try(Jedis jedis = getJedis()) {
            String value = jedis.get(gson.toJson(key));
            if (value == null) {
                return null;
            } else {
                jedis.del(gson.toJson(key));
                return gson.fromJson(value, valueType);
            }
        }
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        try (Jedis jedis = getJedis()) {
            for (Entry<? extends K, ? extends V> kvEntry : m.entrySet()) {
                    jedis.set(gson.toJson(kvEntry.getKey()), gson.toJson(kvEntry.getValue()));
            }
        }
    }

    @Override
    public void clear() {
        try(Jedis jedis = getJedis()) {
            jedis.flushDB();
        }
    }

    @Override
    public Set<K> keySet() {
        Set<K> keysSet = new HashSet<>();
        try (Jedis jedis = getJedis()) {
            do {
                ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
                List<String> keys = scanResult.getResult();
                for (String key : keys) {
                    K k = gson.fromJson(key, keyType);
                    keysSet.add(k);
                }
                cursor = scanResult.getCursor();
            } while (!cursor.equals(ScanParams.SCAN_POINTER_START));
        }
        return keysSet;
    }

    @Override
    public Collection<V> values() {
        ArrayList<V> values = new ArrayList<>();
        try (Jedis jedis = getJedis()) {
            do {
                ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
                List<String> keys = scanResult.getResult();
                for (String key : keys) {
                    String valueRedis = jedis.get(key);
                    if (valueRedis != null) {
                        values.add(gson.fromJson(valueRedis, valueType));
                    }
                }
                cursor = scanResult.getCursor();
            } while (!cursor.equals(ScanParams.SCAN_POINTER_START));
        }
        return values;
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        Set<Entry<K, V>> entrySet = new HashSet<>();
        try (Jedis jedis = getJedis()) {
            do {
                ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
                List<String> keys = scanResult.getResult();
                for (String key : keys) {
                    String valueRedis = jedis.get(key);
                    if (valueRedis != null) {
                        entrySet.add(new AbstractMap.SimpleEntry<>(gson.fromJson(key, keyType), gson.fromJson(valueRedis, valueType)));
                    }
                }
                cursor = scanResult.getCursor();
            } while (!cursor.equals(ScanParams.SCAN_POINTER_START));
        }
        return entrySet;
    }
}
