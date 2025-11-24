package org.redis.map;

import org.redis.scan.ScanIterator;
import org.redis.serializer.Serializer;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.resps.ScanResult;

import java.util.*;

public class RedisMap<K, V> implements Map<K, V> {

    private final JedisPool pool;
    private final String redisKey;
    private final Serializer<K> keySerializer;
    private final Serializer<V> valueSerializer;
    private final Class<K> keyClass;
    private final Class<V> valueClass;

    public RedisMap(JedisPool pool,
                    String redisKey,
                    Serializer<K> keySerializer,
                    Serializer<V> valueSerializer,
                    Class<K> keyClass,
                    Class<V> valueClass) {
        this.pool = Objects.requireNonNull(pool, "pool must not be null");
        this.redisKey = Objects.requireNonNull(redisKey, "redisKey must not be null");
        this.keySerializer = Objects.requireNonNull(keySerializer, "keySerializer must not be null");
        this.valueSerializer = Objects.requireNonNull(valueSerializer, "valueSerializer must not be null");
        this.keyClass = Objects.requireNonNull(keyClass, "keyClass must not be null");
        this.valueClass = Objects.requireNonNull(valueClass, "valueClass must not be null");
    }

    private String serializeKey(K key) {
        Objects.requireNonNull(key, "key must not be null");
        return keySerializer.serialize(key);
    }

    private String serializeValue(V value) {
        Objects.requireNonNull(value, "value must not be null");
        return valueSerializer.serialize(value);
    }

    private K deserializeKey(String raw) {
        return keySerializer.deserialize(raw);
    }

    private V deserializeValue(String raw) {
        return valueSerializer.deserialize(raw);
    }

    @Override
    public int size() {
        try (Jedis jedis = pool.getResource()) {
            long len = jedis.hlen(redisKey);
            if (len > Integer.MAX_VALUE) {
                throw new IllegalStateException("Redis hash size exceed Integer.MAX_VALUE: " + len);
            }
            return (int) len;
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!keyClass.isInstance(key)) return false;
        K castedKey = keyClass.cast(key);
        try (Jedis jedis = pool.getResource()) {
            return jedis.hexists(redisKey, serializeKey(castedKey));
        }
    }

    @Override
    public boolean containsValue(Object value) {
        if (!valueClass.isInstance(value)) return false;
        V castedValue = valueClass.cast(value);
        Iterator<V> it = new ScanIterator<>(this::scanValues);
        while (it.hasNext()) {
            if (Objects.equals(it.next(), castedValue)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public V get(Object key) {
        if (!keyClass.isInstance(key)) return null;
        K castedKey = keyClass.cast(key);
        try (Jedis jedis = pool.getResource()) {
            String raw = jedis.hget(redisKey, serializeKey(castedKey));
            return raw != null ? deserializeValue(raw) : null;
        }
    }

    @Override
    public V put(K key, V value) {
        String serializeKey = serializeKey(key);
        String serializeValue = serializeValue(value);
        try (Jedis jedis = pool.getResource()) {
            String prev = jedis.hget(redisKey, serializeKey);
            jedis.hset(redisKey, serializeKey, serializeValue);
            return prev != null ? deserializeValue(prev) : null;
        }
    }

    @Override
    public V remove(Object key) {
        if (!keyClass.isInstance(key)) return null;
        K castedKey = keyClass.cast(key);
        String serializeKey = serializeKey(castedKey);
        try (Jedis jedis = pool.getResource()) {
            String prev = jedis.hget(redisKey, serializeKey);
            if (prev != null) jedis.hdel(redisKey, serializeKey);
            return prev != null ? deserializeValue(prev) : null;
        }
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        if (m == null || m.isEmpty()) return;
        Map<String, String> bulk = new HashMap<>(m.size());
        for (Entry<? extends K, ? extends V> e : m.entrySet()) {
            bulk.put(serializeKey(e.getKey()), serializeValue(e.getValue()));
        }
        try (Jedis jedis = pool.getResource()) {
            jedis.hset(redisKey, bulk);
        }
    }

    @Override
    public void clear() {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(redisKey);
        }
    }

    @Override
    public Set<K> keySet() {
        Set<K> keys = new HashSet<>();
        Iterator<K> it = new ScanIterator<>(this::scanKeys);
        while (it.hasNext()) {
            keys.add(it.next());
        }
        return keys;
    }

    @Override
    public Collection<V> values() {
        List<V> values = new ArrayList<>();
        Iterator<V> it = new ScanIterator<>(this::scanValues);
        while (it.hasNext()) {
            values.add(it.next());
        }
        return values;
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        Set<Entry<K, V>> entries = new HashSet<>();
        Iterator<Entry<K, V>> it = new ScanIterator<>(this::scanEntries);
        while (it.hasNext()) {
            entries.add(it.next());
        }
        return entries;
    }

    private ScanResult<K> scanKeys(String cursor) {
        try (Jedis jedis = pool.getResource()) {
            ScanResult<Map.Entry<String, String>> result = jedis.hscan(redisKey, cursor);
            List<K> keys = new ArrayList<>(result.getResult().size());
            for (Map.Entry<String, String> e : result.getResult()) {
                keys.add(deserializeKey(e.getKey()));
            }
            return new ScanResult<>(result.getCursor(), keys);
        }
    }

    private ScanResult<V> scanValues(String cursor) {
        try (Jedis jedis = pool.getResource()) {
            ScanResult<Map.Entry<String, String>> result = jedis.hscan(redisKey, cursor);
            List<V> vals = new ArrayList<>(result.getResult().size());
            for (Map.Entry<String, String> e : result.getResult()) {
                vals.add(deserializeValue(e.getValue()));
            }
            return new ScanResult<>(result.getCursor(), vals);
        }
    }

    private ScanResult<Entry<K, V>> scanEntries(String cursor) {
        try (Jedis jedis = pool.getResource()) {
            ScanResult<Map.Entry<String, String>> result = jedis.hscan(redisKey, cursor);
            List<Entry<K, V>> list = new ArrayList<>(result.getResult().size());
            for (Map.Entry<String, String> e : result.getResult()) {
                list.add(new AbstractMap.SimpleEntry<>(
                        deserializeKey(e.getKey()),
                        deserializeValue(e.getValue())
                ));
            }
            return new ScanResult<>(result.getCursor(), list);
        }
    }
}